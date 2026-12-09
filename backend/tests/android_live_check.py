"""Run against an isolated development database with EXPOSE_DEV_CODES enabled."""
from pathlib import Path
import uuid
import secrets
import requests

base = "http://127.0.0.1:18696/api/"
email = f"garden{uuid.uuid4().hex[:10]}@example.com"
secret = secrets.token_hex(9)+"G8!"
auth = {}

def check(method,path,expected=200,**args):
    result = requests.request(method,base+path,timeout=120,**args)
    print(method,path,result.status_code,flush=True)
    assert result.status_code in ([expected] if isinstance(expected,int) else expected)
    return result.json()

if __name__ == "__main__":
    check("GET","auth/me",401)
    reg = dict(email=email,password=secret,confirm_password=secret,
               child_name="Tester",full_name="QA Garden",child_age=7,language="Tamil")
    check("POST","auth/register",422,json={**reg,"child_age":1})
    check("POST","auth/register",[200,201],json=reg)
    check("POST","auth/register",400,json=reg)
    token = check("POST","auth/login",json=dict(email=email,password=secret))["access_token"]
    auth = {"Authorization": "Bearer "+token}
    assert check("GET","auth/me",headers=auth)["email"] == email
    for path,body in [("personal",{"full_name":"Garden QA"}),("child",{"child_name":"Test Child","child_age":8})]:
        obj=check("PATCH","profile/"+path,headers=auth,json=body)
        assert "password_hash" not in obj
        assert all(obj[key]==val for key,val in body.items())
    assert check("GET","profile",headers=auth)["child_age"] == 8
    assert len(check("GET","therapy/lessons",headers=auth))==16
    check("GET","progress/summary/other",403,headers=auth)
    check("POST","progress/save",[400,401,403,422],headers=auth,json={"accuracy":100})
    def upload(name,content,media):
        return check("POST","evaluate/speech",[200,400,415,422],headers=auth,
            files={"audio":(name,content,media)},data=dict(target_phoneme="a",lesson_id="1"))
    assert not upload("invalid.wav",b"invalid","audio/wav").get("scorable")
    wav=Path(__file__).parents[2]/"frontend/public/assets/tamil-reference/letter-a-human.wav"
    import os
    if os.getenv("GARDEN_AAC"):
        result=upload("practice.m4a",Path(os.environ["GARDEN_AAC"]).read_bytes(),"audio/mp4")
    else:
        result=upload("voice.wav",wav.read_bytes(),"audio/wav")
    print("Scorable",result.get("scorable"),result.get("error"),result.get("feedback"))
    assert result.get("scorable") and 0<=result["accuracy"]<=100
    for duplicate in (False,True):
        saved=check("POST","progress/save",headers=auth,json={"evaluation_receipt":result["evaluation_receipt"]})
        assert saved["already_saved"]==duplicate
    assert check("GET","progress/summary/me",headers=auth)["total_sessions"]==1
    check("GET","parent/weekly",headers=auth)
    code=check("POST","auth/forgot-password",json={"email":email})["dev_otp"]
    reset=dict(email=email,otp=code,new_password=secret+"X")
    check("POST","auth/reset-password",422,json={**reset,"new_password":"weak"})
    check("POST","auth/reset-password",json=reset)
    check("POST","auth/reset-password",400,json=reset)
    check("GET","auth/me",401,headers=auth)
    check("POST","auth/login",json=dict(email=email,password=secret+"X"))
    check("POST","auth/logout",headers=auth)
    print("PASS")
