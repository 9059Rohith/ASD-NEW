"""Connectivity and decoder checks only. These references are not held-out speech."""
from pathlib import Path
import json, requests, secrets, os
base='http://127.0.0.1:18696/api/'
password=secrets.token_hex(12)+'Q7!'
email=secrets.token_hex(7)+'@example.com'
res=requests.post(base+'auth/register',json=dict(email=email,password=password,confirm_password=password,child_name='Synthetic',full_name='Development QA',child_age=7))
res.raise_for_status()
headers={'Authorization':'Bearer '+res.json()['access_token']}
p=Path(__file__).resolve().parents[1]/'app/src/main'
catalog=json.loads((p/'assets/lessons.json').read_text(encoding='utf-8-sig'))
for l in catalog:
    ph=l['phoneme']
    content=(p/'res/raw'/('voice_'+ph+'.wav')).read_bytes()
    response=requests.post(base+'evaluate/speech',headers=headers,files={'audio':('voice.wav',content,'audio/wav')},
        data={'target_phoneme':ph,'lesson_id':l['id']},timeout=180)
    response.raise_for_status()
    v=response.json()
    print(ph,v.get('scorable'),v.get('accuracy'),v.get('error'),bool(v.get('evaluation_receipt')),v.get('feedback','')[:100],flush=True)
    assert not v.get('scorable') or (0<=v['accuracy']<=100 and v['evaluation_receipt'])
    if os.getenv('QA_OUTPUT'):
        # Restrict QA records to data types. Never persist tokens, identity or audio.
        print({k:type(x).__name__ for k,x in v.items() if k in ('syllable_scores','actual_phonemes','expected_phonemes','weakest_syllable','transcription')})
