"""Run after opening Home. Uses accessibility descriptions and text, no app shortcuts."""
from device import *

def words(listening=False):
    for step in range(4):
        if listening:
            click("Play word")
            time.sleep(.8)
        ns=nodes()
        if not listening:
            name=next(n['content-desc'] for n in ns if n['content-desc'] in ['Mother','Father','Tree','Fruit'])
            if step==0:snap("picture")
            press(find("~"+name,ns))
        else:
            if step==0:snap("listening")
            # Deliberately try answers in sequence to check the hint and retry loop.
            for name in ["Mother","Father","Tree","Fruit"]:
                if find("You found it!",ns) or find("Four discoveries!",ns):break
                n=find("~·   "+name,ns)
                if not n:n=get("~·   "+name,True)
                press(n)
                time.sleep(1)
                ns=nodes()
        click("Finish" if step==3 else "Next card",True)
        time.sleep(1)
    print("PASS", "Listening" if listening else "Pictures")

if __name__=="__main__":
    click("Learn")
    click("Picture pairs")
    words()
    click("Listening garden")
    words(True)
    click("Candle game",True)
    click("Start game",True)
    get("Stop game",True)
    snap("candle")
    click("Stop game",True)
    get("Start game",True)
    back()
    click("Progress")
    get("~Last 7 days")
    snap("playhistory")
    print("PASS local play history")
