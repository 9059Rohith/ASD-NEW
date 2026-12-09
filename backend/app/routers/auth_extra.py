"""Auth extras — password reset (OTP), email verification, sessions, refresh."""
from fastapi import APIRouter, Depends, HTTPException, status, Request
from pydantic import BaseModel, EmailStr, Field
from datetime import timedelta
import time
import asyncio
import smtplib
import ssl
from email.message import EmailMessage
from pydantic import field_validator
from ..models.user import UserCreate
import bcrypt
import secrets
from ..database import get_database
from ..utils.jwt_handler import create_access_token, get_current_user
from ..utils.rate_limit import RateLimiter
from ..utils.mongo import serialize, oid, now
from ..config import settings

router = APIRouter(prefix="/api/auth", tags=["auth"])

otp_rate_limit = RateLimiter(times=5, seconds=60)


class ForgotPasswordRequest(BaseModel):
    email: EmailStr


class VerifyOtpRequest(BaseModel):
    email: EmailStr
    otp: str = Field(pattern=r"^[0-9]{6}$")


class ResetPasswordRequest(BaseModel):
    email: EmailStr
    otp: str = Field(pattern=r"^[0-9]{6}$")
    new_password: str = Field(min_length=10, max_length=72)

    @field_validator("new_password")
    @classmethod
    def strong(cls, value: str):
        if len(value.encode()) > 72 or value != value.strip():
            raise ValueError("Invalid password length or surrounding whitespace")
        return UserCreate.validate_password_strength(value)


def _deliver(email: str, otp: str):
    msg = EmailMessage()
    msg["From"] = settings.SMTP_FROM
    msg["To"] = email
    msg["Subject"] = "VaakMitra password reset"
    msg.set_content(f"Your code is {otp}. It expires in 10 minutes. Never share this code.")
    tls = ssl.create_default_context()
    implicit = settings.SMTP_PORT == 465
    client = smtplib.SMTP_SSL if implicit else smtplib.SMTP
    with client(settings.SMTP_HOST, settings.SMTP_PORT, timeout=12,
                **({"context": tls} if implicit else {})) as smtp:
        if not implicit:
            smtp.starttls(context=tls)
        if settings.SMTP_USERNAME:
            smtp.login(settings.SMTP_USERNAME, settings.SMTP_PASSWORD)
        smtp.send_message(msg)


def _hash(value: str) -> str:
    return bcrypt.hashpw(value.encode(), bcrypt.gensalt()).decode()


def _check(value: str, hashed: str) -> bool:
    try:
        return bcrypt.checkpw(value.encode(), hashed.encode())
    except Exception:
        return False


@router.post("/forgot-password", dependencies=[Depends(otp_rate_limit)])
async def forgot_password(payload: ForgotPasswordRequest):
    """Issue a 6-digit OTP for password reset (valid 10 minutes)."""
    db = get_database()
    if not settings.EXPOSE_DEV_CODES and not (settings.SMTP_HOST and settings.SMTP_FROM):
        raise HTTPException(503, "Recovery email is unavailable")
    user = await db.users.find_one({"email": payload.email.lower()})
    # Always respond success to avoid leaking which emails exist.
    if not user:
        return {"message": "If that email exists, an OTP has been sent."}
    otp = f"{secrets.randbelow(900000) + 100000}"
    await db.password_resets.delete_many({"email": payload.email.lower()})
    issued = await db.password_resets.insert_one({
        "email": payload.email.lower(), "user_id": user["_id"], "otp_hash": await asyncio.to_thread(_hash, otp),
        "expires_at": now() + timedelta(minutes=10), "used": False, "created_at": now(),
    })
    if not settings.EXPOSE_DEV_CODES:
        try:
            await asyncio.to_thread(_deliver, payload.email.lower(), otp)
        except (OSError, smtplib.SMTPException):
            await db.password_resets.delete_one({"_id": issued.inserted_id})
            raise HTTPException(503, "Recovery email is unavailable") from None
    result = {"message": "If that email exists, an OTP has been sent."}
    if settings.EXPOSE_DEV_CODES:
        result["dev_otp"] = otp
    return result


@router.post("/verify-otp", dependencies=[Depends(otp_rate_limit)])
async def verify_otp(payload: VerifyOtpRequest):
    """Verify an OTP without consuming it (used by the verify screen)."""
    db = get_database()
    rec = await db.password_resets.find_one({"email": payload.email.lower(), "used": False})
    if not rec or "user_id" not in rec or rec["expires_at"] < now() or not await asyncio.to_thread(_check, payload.otp, rec["otp_hash"]):
        raise HTTPException(status_code=400, detail="Invalid or expired OTP")
    return {"message": "OTP verified", "valid": True}


@router.post("/reset-password", dependencies=[Depends(otp_rate_limit)])
async def reset_password(payload: ResetPasswordRequest):
    """Consume the OTP and set a new password."""
    db = get_database()
    rec = await db.password_resets.find_one({"email": payload.email.lower(), "used": False})
    if not rec or "user_id" not in rec or rec["expires_at"] < now() or not await asyncio.to_thread(_check, payload.otp, rec["otp_hash"]):
        raise HTTPException(status_code=400, detail="Invalid or expired OTP")
    taken = await db.password_resets.find_one_and_update(
        {"_id": rec["_id"], "used": False, "expires_at": {"$gt": now()}},
        {"$set": {"used": True, "used_at": now()}})
    if not taken:
        raise HTTPException(400, "Invalid or expired OTP")
    password_hash = await asyncio.to_thread(_hash, payload.new_password)
    await db.users.update_one({"_id": rec["user_id"], "email": payload.email.lower()},
                              {"$set": {"password_hash": password_hash, "password_changed_ms": time.time_ns() // 1_000_000}})
    return {"message": "Password reset successful"}


# ---- Email verification -------------------------------------------------------

@router.post("/verify-email/request")
async def request_email_verification(current_user: dict = Depends(get_current_user)):
    """Send an email-verification OTP for the current user."""
    db = get_database()
    otp = f"{secrets.randbelow(900000) + 100000}"
    await db.email_verifications.delete_many({"user_id": str(current_user["_id"])})
    await db.email_verifications.insert_one({
        "user_id": str(current_user["_id"]), "otp_hash": _hash(otp),
        "expires_at": now() + timedelta(minutes=15), "created_at": now(),
    })
    result = {"message": "Verification code sent"}
    if settings.EXPOSE_DEV_CODES:
        result["dev_otp"] = otp
    return result


@router.post("/verify-email/confirm")
async def confirm_email_verification(payload: dict, current_user: dict = Depends(get_current_user)):
    """Confirm the email-verification OTP and flag the account verified."""
    db = get_database()
    otp = payload.get("otp", "")
    rec = await db.email_verifications.find_one({"user_id": str(current_user["_id"])})
    if not rec or rec["expires_at"] < now() or not _check(otp, rec["otp_hash"]):
        raise HTTPException(status_code=400, detail="Invalid or expired code")
    await db.users.update_one({"_id": current_user["_id"]}, {"$set": {"email_verified": True, "verified_at": now()}})
    await db.email_verifications.delete_many({"user_id": str(current_user["_id"])})
    return {"message": "Email verified"}


# ---- Sessions & refresh -------------------------------------------------------

@router.post("/refresh")
async def refresh_token(current_user: dict = Depends(get_current_user)):
    """Issue a fresh access token for an already-authenticated user."""
    token = create_access_token(data={"sub": current_user["email"], "role": current_user["role"]})
    return {"access_token": token, "token_type": "bearer"}


@router.get("/sessions")
async def list_sessions(current_user: dict = Depends(get_current_user)):
    """List recorded login sessions for this account."""
    db = get_database()
    rows = await db.sessions.find({"user_id": str(current_user["_id"])}).sort("created_at", -1).limit(50).to_list(length=50)
    return {"sessions": serialize(rows)}


@router.delete("/sessions/{session_id}")
async def revoke_session(session_id: str, current_user: dict = Depends(get_current_user)):
    """Revoke a specific session record."""
    db = get_database()
    result = await db.sessions.delete_one({"_id": oid(session_id), "user_id": str(current_user["_id"])})
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Session not found")
    return {"message": "Session revoked"}
