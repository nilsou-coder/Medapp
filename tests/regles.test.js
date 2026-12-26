const assert=require('assert'),R=require('../app/src/main/assets/regles.js');
const C=id=>R.CALCULS.find(c=>c.id===id).f,txt=(id,v)=>C(id)(v).map(l=>l.slice(0,2).join(' : ')).join('\n').replace(/[\u202f\u00a0]/g,' ');
// triage : les 128 combinaisons
for(let k=0;k<128;k++){const s=[...Array(7)].map((_,i)=>!!(k>>i&1)),[va,he,re,lva,fr,po,co]=s;assert.equal(R.trier(s),va?'CHARLIE':he?'ALPHA':!re?(lva?'ALPHA':'DEPASSE'):fr||!po||!co?'ALPHA':'BRAVO')}
// JumpSTART : les 512 combinaisons
for(let k=0;k<512;k++){const s=[...Array(9)].map((_,i)=>!!(k>>i&1)),[ma,he,re,ou,fr,po,co,pa,cinq]=s;assert.equal(R.trier(s,true),ma?'CHARLIE':he?'ALPHA':!re?(ou?'ALPHA':!pa?'DEPASSE':cinq?'ALPHA':'DEPASSE'):fr||!po||!co?'ALPHA':'BRAVO')}
assert.equal(R.trier([false,false,false,false,null,null,null,true,null],true),null);
assert.equal(R.trier(Array(7).fill(null)),null);
assert.equal(R.mgap(15,130,25,false),29);assert.equal(R.mgap(3,50,70,true),3);
assert.equal(R.batt({age:80,pas:50,gcs:3,fr:35,fc:130,pen:true,hv:true}),27);assert.equal(R.batt({age:30,pas:120,gcs:15,fr:16,fc:80,pen:false,hv:false}),0);
// Lund et Browder : 100 % à chaque âge
for(const a of[0,1,5,10,15,40]){const z=k=>R.lb(k,a),f=z('tete')+z('cou')+z('thorax')+z('abdomen')+2*(z('bras')+z('avantbras')+z('main')+z('cuisse')+z('jambe')+z('pied'));assert.equal(2*f+z('perinee')+2*z('fesse'),100,'LB '+a)}
// exemples chiffrés du référentiel p.228
let t=txt('brule',{poids:70,scb:60});assert(/1 400 mL/.test(t)&&/1 000 mL\/h/.test(t)&&/394 mL\/h de Ringer \+ 2 100 mL de PLYO/.test(t),t);
t=txt('brule',{poids:70,scb:50});assert(/500 mL\/h/.test(t));t=txt('brule',{poids:100,scb:30});assert(/500 mL\/h/.test(t));
assert(/8 mL\/h = 40 µg\/h/.test(txt('entretien',{poids:80}))&&/8 mL\/h/.test(txt('entretien',{poids:80})));
assert(/160 mg = 6,4 mL/.test(txt('isr',{poids:80})));assert(/80 mg = 3,2 mL/.test(txt('isr',{poids:80,choc:1})));
assert(/40 mg = 0,8 mL/.test(txt('intranasal',{poids:75})));assert(/20 mg = 0,4 mL/.test(txt('intranasal',{poids:75,choc:1})));assert(/Contre-indiqué/.test(txt('intranasal',{poids:75,choc:1})));assert(/Hors tableau/.test(txt('intranasal',{poids:40})));
assert(/16 mg = 1,6 mL/.test(txt('antalgie',{poids:80})));assert(/Pas dans ce protocole/.test(txt('antalgie',{poids:80,choc:1})));
assert(/0,2 mg = 2 mL/.test(txt('pediatrie',{poids:20,age:6}))&&/80 J/.test(txt('pediatrie',{poids:20,age:6})));
assert(/0,5 mg = 0,5 mL/.test(txt('anaphylaxie',{poids:80})));assert(/0,2 mg = 0,2 mL/.test(txt('anaphylaxie',{poids:20,age:6})));
assert(/Débit à régler : 4,8 mL\/h/.test(txt('pse',{poids:80,mg:4,vol:40,dose:.1,u:'µg/kg/min'})));assert(/délivrée : 0,1 µg\/kg\/min/.test(txt('pse',{poids:80,mg:4,vol:40,debit:4.8,u:'µg/kg/min'})));
assert(/0,1 µg\/kg\/min/.test(txt('norad',{poids:80,debit:5})));
assert(/2 h 15 min/.test(txt('o2',{vol:5,bar:150,debit:5})));assert(/500 mL\/h/.test(txt('perfusion',{vol:500,min:60})));
assert(/5 mm/.test(txt('isrped',{poids:18,age:5})));assert.equal(R.sonde(10),6.5);
for(const s of R.SCORES){assert(s.f(0)&&s.f(99));s.i.forEach(i=>assert(i.o.length>1))}
for(const c of R.CALCULS)c.f({});
console.log('règles : OK');
