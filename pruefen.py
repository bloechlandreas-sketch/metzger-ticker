"""Prüft inhalt.json und schreibt daraus app/src/main/assets/inhalt.js."""
import json, re, datetime, pathlib
R = pathlib.Path(__file__).parent
d = json.loads((R/'inhalt.json').read_text('utf-8'))
tag = datetime.date.fromisoformat
assert d['v'] == 1; tag(d['stand'])
for n in d['neuigkeiten']: assert n['datum'] and n['titel'] and 'text' in n
m = d['mittag']; p = m['pause']
if p: assert tag(p['von']) <= tag(p['bis']) and p['text']
for w in m['wochen']:
    assert tag(w['montag']).weekday() == 0, w['montag'] + ' ist kein Montag'
    assert len(w['gerichte']) == 5
for x in m['imbiss'] + d['angebot']['artikel']:
    assert isinstance(x['preis'], (int, float)) and 0 < x['preis'] < 500, x
for x in d['angebot']['artikel']: assert x['einheit']
assert len(d['laeden']) >= 1
for l in d['laeden']:
    for a, b in l['werktag'] + l['samstag']: assert re.fullmatch(r'\d\d:\d\d', a) and re.fullmatch(r'\d\d:\d\d', b) and a < b
(R/'app/src/main/assets/inhalt.js').write_text('window.INHALT=' + json.dumps(d, ensure_ascii=False, indent=1) + ';\n', 'utf-8')
print('inhalt.json ist in Ordnung, Stand', d['stand'])
