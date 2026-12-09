"""Device smoke tests. Use only a dedicated emulator and a synthetic QA account."""
import os,re,time,subprocess as sp,xml.etree.ElementTree as ET
from pathlib import Path
serial=os.environ.get("ANDROID_SERIAL","emulator-5582")
assert serial.startswith("emulator-")
pkg="com.team96.speakeasy"+(".debug" if os.getenv("DEBUG_APP") else "")
out=Path(os.environ.get("QA_OUTPUT","qa-output"))
out.mkdir(parents=True,exist_ok=True)

def adb(*args):
    return sp.check_output(["adb","-s",serial,*map(str,args)],timeout=120)
def sh(*args):
    return adb("shell",*args).decode(errors="replace").strip()
def launch():
    sh("am","start","-W","-n",pkg+"/com.team96.speakeasy.MainActivity")
    time.sleep(2)
def snap(name):
    (out/(name+".png")).write_bytes(adb("exec-out","screencap","-p"))
def nodes():
    for _ in range(4):
        try:
            result=sh("uiautomator","dump","/sdcard/garden.xml")
            if "dumped to" not in result.lower():
                time.sleep(.75)
                continue
            return [n.attrib for n in ET.fromstring(adb("exec-out","cat","/sdcard/garden.xml")).iter("node")]
        except (ET.ParseError,sp.CalledProcessError):time.sleep(1)
    raise RuntimeError("No UI tree")
def labels(ns):
    return [n["text"] or n["content-desc"] for n in ns if (n["text"] or n["content-desc"]) and n["password"]!="true"]
def find(text,ns):
    return next((n for n in ns if (text in (n["text"],n["content-desc"]) or (text.startswith("~") and text[1:] in n["text"])) and n["enabled"]=="true"),None)
def get(text,scroll=False):
    for i in range(5):
        ns=nodes()
        n=find(text,ns)
        if n:
            print("PASS",text,flush=True)
            return n
        if scroll: swipe()
        else: time.sleep(.6)
    snap("unexpected")
    raise AssertionError((text,labels(ns)))
def swipe():
    sh("input swipe 350 1180 350 390 400")
    time.sleep(.5)
def tap(x,y):
    sh("input tap",x,y)
    time.sleep(.65)
def press(n):
    x,y,u,v=map(int,re.findall(r"\d+",n["bounds"]))
    tap((x+u)//2,(y+v)//2)
def click(text,scroll=False):
    press(get(text,scroll))
def back():
    sh("input keyevent 4")
    time.sleep(.7)
def game():
    for i in range(4):
        ns=nodes()
        clue=next(a for a in labels(ns) if a in ["A big smile","A downturned mouth and a tear","Wide eyes and a round mouth","Closed eyes and a soft smile"])
        right={"A big smile":"Happy","A downturned mouth and a tear":"Sad","Wide eyes and a round mouth":"Surprised","Closed eyes and a soft smile":"Calm"}[clue]
        if i==0:
            press(find("Calm" if right!="Calm" else "Happy",ns))
            snap("hint")
        click(right,True)
        if i==3:snap("celebration")
        click("Next card" if i<3 else "Finish")
if __name__=="__main__":
    launch()
    get("Explore offline")
    snap("welcome")
    click("Explore offline")
    get("Today’s garden")
    snap("home")
    click("Learn")
    get("Tamil sounds")
    snap("learn")
    click("Tamil sounds")
    get("அ")
    snap("library")
    click("அ")
    get("Listen")
    snap("practice")
    click("Listen")
    click("Finish without a score",True)
    get("Lovely practice!")
    click("Next sound")
    get("ஆ")
    back()
    back()
    click("Feeling faces")
    get("Happy",True)
    snap("feelings")
    game()
    click("Progress")
    get("~Last 7 days")
    snap("progress")
    click("My badges",True)
    get("~Earned")
    snap("badges")
    back()
    click("Family")
    get("For caregivers")
    snap("family")
    click("Preferences",True)
    click("Reduce motion")
    click("Slower listening examples")
    click("Raise goal")
    snap("settings")
    back()
    click("Help & privacy",True)
    get("Privacy",True)
    back()
    click("Home")
    get("~ / 4")
    print("PASS complete release path")
