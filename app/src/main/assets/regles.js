// Règles de calcul : aucune dépendance à l'affichage. Testées par tests/regles.test.js
const SC='Référentiel Sauvetage au combat V4 (09/07/2025), ';
const AV='À vérifier : connaissance générale, source non relue';
const nb=(x,d=1)=>x==null||!isFinite(x)?'?':(+x.toFixed(d)).toLocaleString('fr-FR');
const ent=(a,b,d=1)=>nb(a,d)+' à '+nb(b,d);

// ---- Triage START X-ABC (p.18) ----
const QUESTIONS=['Valide (marche) ?','Hémorragie massive non traitée ?','Respire ?','Respire après libération des voies aériennes ?','FR > 30 ou < 8 ?','Pouls radial perçu ?','Conscient ?'];
const QUESTIONS_ENFANT=['Marche ?','Hémorragie massive non traitée ?','Respire ?','Respire après ouverture des voies aériennes ?','FR < 15 ou > 45 ?','Pouls périphérique perçu ?','Éveillé, réagit à la voix, ou réaction adaptée à la douleur ?','Apnée : pouls perçu ?','Respire après 5 insufflations ?'];
// Rend les questions posées et la catégorie (null = incomplet). petit = JumpSTART, jusqu'à 8 ans.
function parcours(s,petit){const r=[];let c=null;const d=i=>{r.push(i);return s[i]},fin=x=>({r,c:x});
 let v=d(0);if(v==null)return fin(null);if(v)return fin('CHARLIE');
 v=d(1);if(v==null)return fin(null);if(v)return fin('ALPHA');
 v=d(2);if(v==null)return fin(null);
 if(!v){v=d(3);if(v==null)return fin(null);if(v)return fin('ALPHA');if(!petit)return fin('DEPASSE');
  v=d(7);if(v==null)return fin(null);if(!v)return fin('DEPASSE');v=d(8);return fin(v==null?null:v?'ALPHA':'DEPASSE')}
 v=d(4);if(v==null)return fin(null);if(v)return fin('ALPHA');v=d(5);if(v==null)return fin(null);if(!v)return fin('ALPHA');
 v=d(6);return fin(v==null?null:v?'BRAVO':'ALPHA')}
const trier=(s,petit)=>parcours(s,petit).c;

// ---- Scores automatiques ----
const gcsDe=m=>m&&m.y&&m.v&&m.m?m.y+m.v+m.m:null;
const mgap=(g,p,age,pen)=>g==null||p==null||age==null||pen==null?null:g+(p>120?5:p>=60?3:0)+(age<60?5:0)+(pen?0:4);
// Ageron 2021 : FR ou SpO2 au choix
function batt(o){if(o.age==null||o.pas==null||o.gcs==null||o.fc==null||(o.fr==null&&o.spo2==null)||o.pen==null||o.hv==null)return null;
 return (o.age>=75?2:o.age>=65?1:0)+(o.pas<60?14:o.pas<100?5:0)+(o.gcs<=8?4:o.gcs<=12?3:0)+((o.fr!=null?o.fr<10||o.fr>=30:o.spo2<90)?2:0)+(o.fc>100?1:0)+(o.pen?2:0)+(o.hv?2:0)}
const qsofa=o=>o.fr==null||o.pas==null||o.gcs==null?null:(o.fr>=22)+(o.pas<=100)+(o.gcs<15);

// ---- Surface brûlée : Lund et Browder, par face (avant ou arrière) ----
const LB_AGE=[0,1,5,10,15,18];
const LB={tete:[9.5,8.5,6.5,5.5,4.5,3.5],cuisse:[2.75,3.25,4,4.25,4.5,4.75],jambe:[2.5,2.5,2.75,3,3.25,3.5],
 cou:1,thorax:6.5,abdomen:6.5,bras:2,avantbras:1.5,main:1.25,perinee:1,fesse:2.5,pied:1.75};
function lb(zone,age){const v=LB[zone];if(!Array.isArray(v))return v||0;let i=0;LB_AGE.forEach((a,j)=>{if((age==null?18:age)>=a)i=j});return v[i]}

// ---- Scores à cocher ----
const on=(q,p=1)=>({q,o:[['Non',0],['Oui',p]]});
const SCORES=[
{id:'apgar',n:'Apgar',t:'nouveau-né accouchement',src:'Apgar 1953',i:[
 {q:'Fréquence cardiaque',o:[['Absente',0],['< 100',1],['≥ 100',2]]},{q:'Respiration',o:[['Absente',0],['Lente, irrégulière',1],['Cri vigoureux',2]]},
 {q:'Tonus',o:[['Flasque',0],['Flexion des extrémités',1],['Mouvements actifs',2]]},{q:'Réactivité',o:[['Nulle',0],['Grimace',1],['Cri, toux',2]]},
 {q:'Coloration',o:[['Bleu ou pâle',0],['Corps rose, extrémités bleues',1],['Tout rose',2]]}],f:s=>s>=7?'Bonne adaptation':s>=4?'Adaptation difficile':'Détresse sévère',nb:'À coter à 1, 5 et 10 min. Ne retarde jamais la réanimation.'},
{id:'silverman',n:'Silverman',t:'nouveau-né respiration',src:'Silverman 1956',i:['Balancement thoraco-abdominal','Tirage intercostal','Entonnoir xiphoïdien','Battement des ailes du nez','Geignement expiratoire'].map((q,k)=>({q,o:k==0?[['Synchrone',0],['Thorax immobile',1],['Balancement',2]]:k==4?[['Absent',0],['Au stéthoscope',1],['À l’oreille',2]]:[['Absent',0],['Discret',1],['Intense',2]]})),f:s=>s==0?'Pas de détresse':s<=4?'Détresse légère à modérée':'Détresse sévère'},
{id:'malinas',n:'Malinas',t:'accouchement transport',src:'SFMU 2010 (régulation). Non validé pour prédire l’imminence (RPP 2022)',i:[
 {q:'Parité',o:[['1',0],['2',1],['3 et +',2]]},{q:'Durée du travail',o:[['< 3 h',0],['3 à 5 h',1],['≥ 6 h',2]]},{q:'Durée des contractions',o:[['< 1 min',0],['1 min',1],['> 1 min',2]]},
 {q:'Intervalle',o:[['> 5 min',0],['3 à 5 min',1],['< 3 min',2]]},{q:'Perte des eaux',o:[['Non',0],['Récente',1],['> 1 h',2]]}],f:s=>s<5?'Risque faible : transport possible':s<=7?'Intermédiaire : toucher vaginal':'Risque important : se préparer à accoucher sur place',nb:'Envie de pousser = accouchement proche, quel que soit le score.'},
{id:'spia',n:'SPIA (≥ 33 SA)',t:'accouchement imminence',src:'Berthier ; items relus sur smurbmpm.fr et clinicaltoubib',i:[
 {q:'Appel pour accouchement imminent ou panique',o:[['Non',0],['Oui',3]]},{q:'Contact avec la parturiente',o:[['Possible',0],['Impossible',3]]},
 {q:'Envie de pousser',o:[['Non',0],['Non évaluée',2],['> 30 min',5],['< 30 min',6]]},{q:'Contractions',o:[['Aucune ou évasives',0],['Non évaluées',4],['Toutes les 4-6 min',5],['Permanentes',8]]},
 on('Antécédent d’accouchement < 1 h ou à domicile',2),on('Âge 26 à 35 ans',3),on('Grossesse non suivie',8),on('Traitement tocolytique',-3),on('Premier accouchement',-7)],f:()=>'Plus le score est haut, plus l’accouchement est proche. À croiser avec le délai de transport.',nb:'Le Prémat-SPIA (< 33 SA) n’est pas inclus : table complète non retrouvée.'},
{id:'race',n:'RACE',t:'AVC thrombectomie',src:'Pérez de la Ossa, Stroke 2014',i:[
 {q:'Paralysie faciale',o:[['Absente',0],['Légère',1],['Modérée à sévère',2]]},{q:'Bras',o:[['Tient > 10 s',0],['Tient < 10 s',1],['Ne lève pas',2]]},{q:'Jambe',o:[['Tient > 5 s',0],['Tient < 5 s',1],['Ne lève pas',2]]},
 {q:'Déviation tête et regard',o:[['Absente',0],['Présente',1]]},{q:'Aphasie (déficit droit) ou agnosie (déficit gauche)',o:[['Absente',0],['Modérée',1],['Sévère',2]]}],f:s=>s>=5?'≥ 5 : occlusion proximale probable, discuter un centre de thrombectomie':'< 5 : occlusion proximale moins probable'},
{id:'heart',n:'HEART',t:'douleur thoracique',src:'Six 2008',i:[
 {q:'Histoire',o:[['Peu évocatrice',0],['Modérée',1],['Très évocatrice',2]]},{q:'ECG',o:[['Normal',0],['Troubles non spécifiques',1],['Sous-décalage ST',2]]},{q:'Âge',o:[['< 45',0],['45-64',1],['≥ 65',2]]},
 {q:'Facteurs de risque',o:[['Aucun',0],['1 ou 2',1],['≥ 3 ou athérome connu',2]]},{q:'Troponine',o:[['Normale',0],['1 à 3 N',1],['> 3 N',2]]}],f:s=>s<=3?'Risque faible':s<=6?'Risque intermédiaire':'Risque élevé'},
{id:'timi',n:'TIMI (sans sus-décalage)',t:'SCA douleur thoracique',src:'Antman 2000',i:['Âge ≥ 65 ans','≥ 3 facteurs de risque coronarien','Sténose coronaire connue ≥ 50 %','Aspirine dans les 7 jours','≥ 2 épisodes d’angor en 24 h','Modification du ST ≥ 0,5 mm','Marqueurs cardiaques élevés'].map(q=>on(q)),f:s=>s<=2?'Risque faible':s<=4?'Risque intermédiaire':'Risque élevé'},
{id:'qsofa',n:'qSOFA',t:'sepsis infection',src:'Sepsis-3, 2016',i:[on('FR ≥ 22/min'),on('PAS ≤ 100 mmHg'),on('Glasgow < 15')],f:s=>s>=2?'≥ 2 : risque élevé si infection suspectée':'< 2 : n’élimine pas un sepsis'},
{id:'ramsay',n:'Ramsay',t:'sédation',src:'Ramsay 1974',i:[{q:'Niveau',o:[['Anxieux, agité',1],['Coopérant, calme',2],['Répond aux ordres',3],['Endormi, réponse vive',4],['Réponse faible',5],['Aucune réponse',6]]}],f:s=>s==1?'Sédation insuffisante':s<=3?'Sédation légère':'Sédation profonde'},
{id:'eva',n:'Douleur (EN / EVA)',t:'douleur',src:SC+'p.167-168',i:[{q:'Intensité',o:[...Array(11)].map((_,k)=>[''+k,k])}],f:s=>s>=4?'≥ 4 : indication d’antalgie':'< 4 : objectif atteint'},
{id:'redflags',n:'Red flags hémorragie',t:'traumatisé sévère transfusion massive',src:'Hamada, Critical Care 2018 (traumatisme fermé)',i:['Indice de choc (FC/PAS) ≥ 1','PAM ≤ 70 mmHg','Hémoglobine capillaire ≤ 13 g/dL','Bassin instable','Intubation préhospitalière'].map(q=>on(q)),f:s=>s>=2?'≥ 2 : hémorragie sévère probable, demander à la régulation d’activer la transfusion massive':'< 2 : poursuivre la surveillance'},
{id:'psl',n:'Critères de transfusion (SC)',t:'transfusion choc hémorragique',src:SC+'p.132',i:['FC > 110','PAS < 90','Traumatisme pénétrant du tronc','Hémoglobine capillaire < 11 g/dL','FAST positive'].map(q=>on(q)),f:s=>s>=2?'≥ 2 : envisager la transfusion préhospitalière':'< 2 : critères non réunis (reste au jugement du médecin)'},
];

// ---- Tableaux du référentiel ----
const bande=(p,t)=>{let r=null;t.forEach(([min,...v])=>{if(p>=min)r=v});return r};
const kIN=(p,choc)=>{const r=bande(p,[[50,30,15],[60,35,15],[70,40,20],[80,45,20],[90,50,25]]);return r&&(choc?r[1]:r[0])};
const kPulv=(p,choc)=>{const r=bande(p,[[50,6,3],[60,8,4],[80,10,5]]);return r&&(choc?r[1]:r[0])};
const sufIN=p=>{const r=bande(p,[[50,15],[60,20],[70,25]]);return r&&r[0]};
const sonde=a=>a==null?null:a<.5?3.5:a<2?4:a<4?4.5:a<6?5:a<8?5.5:a/4+4;

// ---- Calculs. f reçoit les valeurs, rend des lignes [libellé, valeur, alerte?] ou null ----
const P={k:'poids',l:'Poids (kg)',max:250},AGE={k:'age',l:'Âge (ans)',max:120},CHOC={k:'choc',l:'Choc ou détresse respiratoire',b:1};
const CALCULS=[
{id:'isr',n:'Intubation séquence rapide (adulte)',t:'ISR kétamine célocurine étomidate anesthésie',src:SC+'p.70-71 ; étomidate et rocuronium : '+AV,c:[P,{...CHOC,l:'Instabilité hémodynamique'}],fiche:'iot',f:v=>v.poids&&[
 ['Avant l’induction',v.choc?'Noradrénaline débutée et efficace d’abord ; transfusion et remplissage':'Noradrénaline branchée, prête'],
 ['1. Kétamine '+(v.choc?1:2)+' mg/kg IVD',nb(v.poids*(v.choc?1:2),0)+' mg = '+nb(v.poids*(v.choc?1:2)/25)+' mL (250 mg dans 10 mL, 25 mg/mL)'],
 ['2. Célocurine 1 à 1,5 mg/kg IVD, sans délai',ent(v.poids,v.poids*1.5,0)+' mg = '+ent(v.poids/10,v.poids*.15)+' mL (100 mg dans 10 mL)'],
 ['Laryngoscopie','Fin des fasciculations, au plus tard 1 min'],
 ['Célocurine contre-indiquée','Allergie, crush syndrome, brûlé > 48 h, signes ECG d’hyperkaliémie',1],
 ['Alternative civile : étomidate 0,3 mg/kg',nb(v.poids*.3,0)+' mg'],['Alternative civile : rocuronium 1,2 mg/kg',nb(v.poids*1.2,0)+' mg']]},
{id:'entretien',n:'Entretien de la sédation',t:'midazolam sufentanil PSE',src:SC+'p.72-73',c:[P],fiche:'iot',f:v=>v.poids&&[
 ['Bolus initial de sufentanil','10 à 20 µg (2 à 4 mL à 5 µg/mL)'],['Midazolam 1 mg/mL au PSE',nb(v.poids/10)+' mL/h'],['Sufentanil 5 µg/mL au PSE',nb(v.poids/10)+' mL/h = '+nb(v.poids/2,0)+' µg/h'],
 ['Sans PSE : bolus toutes les 30 min',nb(v.poids/20)+' mL de chaque, en alternance toutes les 15 min'],['Adaptation','± 2 mg en bolus ou ± 2 mL/h'],['Priorité','Le premier PSE est réservé à la noradrénaline',1]]},
{id:'norad',n:'Noradrénaline au PSE',t:'amines vasopresseur choc',src:SC+'p.123-124',c:[{...P,opt:1},{k:'debit',l:'Débit actuel (mL/h), facultatif',max:200,opt:1}],fiche:'choc',f:v=>[
 ['Seringue','4 mg (2 mL) + 38 mL de NaCl 0,9 % = 40 mL à 0,1 mg/mL'],['Départ','5 mL/h (0,5 mg/h), puis + 5 mL/h jusqu’à l’objectif'],
 ...(v.poids?[['Équivalent',nb((v.debit||5)*100/60/v.poids,2)+' µg/kg/min à '+nb(v.debit||5)+' mL/h']]:[]),
 ['Sans PSE : adrénaline','1 mg dans 20 mL (0,05 mg/mL) : bolus de 1 mL toutes les 5 min'],['Voie','Dédiée, rien en amont, brassard de l’autre côté',1]]},
{id:'antalgie',n:'Antalgie IV (adulte)',t:'morphine kétamine douleur titration',src:SC+'p.206-207',c:[P,CHOC],fiche:'douleur',f:v=>v.poids&&(v.choc?[['Kétamine IVL','10 à 12,5 mg (1 mL à 10 ou 12,5 mg/mL)'],['Morphine','Pas dans ce protocole',1]]:[
 ['Morphine 1 mg/mL','3 mg (3 mL) toutes les 5 min jusqu’à EN < 4'],['Après 3 bolus : kétamine 0,2 mg/kg IVL',nb(v.poids*.2,0)+' mg = '+nb(v.poids*.02)+' mL à 10 mg/mL ou '+nb(v.poids*.2/12.5)+' mL à 12,5 mg/mL']]).concat([['Surdosage','Stimuler. FR < 10 persistante : naloxone 0,1 mg répétée (0,4 mg dans 10 mL, 2,5 mL)',1]])},
{id:'intranasal',n:'Dose intranasale',t:'kétamine sufentanil MAD PCA nasal',src:SC+'p.212-214',c:[P,CHOC],fiche:'douleur',f:v=>{if(!v.poids)return null;if(v.poids<50)return[['Hors tableau','Le référentiel ne donne pas de dose sous 50 kg',1]];const k=kIN(v.poids,v.choc),n=kPulv(v.poids,v.choc),s=sufIN(v.poids);return[
 ['Kétamine MAD (250 mg/5 mL pur)',k+' mg = '+nb(k/50,2)+' mL au total, moitié par narine'],['Espace mort du MAD','Ajouter 0,1 mL dans la seringue'],['Ou kétamine PCA 5 mg/dose',n+' pulvérisations au total, réparties entre les 2 narines'],
 ['Renouveler après 15 min','Demi-dose si besoin'],['Sufentanil (sans kétamine, équipe entraînée)',v.choc?'Contre-indiqué':s+' µg = '+nb(s/50,1)+' mL (250 µg/5 mL pur)',v.choc],['Contre-indications','Fracas facial, épistaxis abondante, détresse neurologique',1]]}},
{id:'procedurale',n:'Sédation procédurale à la kétamine',t:'geste douloureux midazolam',src:SC+'p.210-211',c:[{...CHOC,l:'Risque d’hypotension'}],fiche:'sedation',f:v=>[
 ['Dilution','50 mg/5 mL pur (10 mg/mL), ou 250 mg dans 20 mL (12,5 mg/mL)'],['Première dose','1 à 2 mL'+(v.choc?', lentement, SANS midazolam':' ± midazolam 1 mg')],['Ensuite','1 mL toutes les 3 min jusqu’à perte du contact'],['Minimum exigé','BAVU et voie veineuse ou IO',1]]},
{id:'propofol',n:'Sédation au propofol',t:'procédurale',src:'Manuel MSD (sédation) ; '+AV,c:[P,{...CHOC,l:'Choc, hypovolémie ou sujet fragile'}],fiche:'sedation',f:v=>v.poids&&(v.choc?[['Propofol','Non recommandé : risque d’hypotension. Préférer la kétamine.',1]]:[
 ['Dose initiale 0,5 à 1 mg/kg IVL',ent(v.poids*.5,v.poids,0)+' mg = '+ent(v.poids*.05,v.poids*.1)+' mL (10 mg/mL)'],['Réinjections 0,25 à 0,5 mg/kg',ent(v.poids*.25,v.poids*.5,0)+' mg = '+ent(v.poids*.025,v.poids*.05)+' mL'],['Risques','Apnée, hypotension : O2, capnographie, BAVU prêt',1]])},
{id:'ketofol',n:'Sédation au kétofol',t:'procédurale kétamine propofol',src:AV,c:[P,{...CHOC,l:'Choc, hypovolémie ou sujet fragile'}],fiche:'sedation',f:v=>v.poids&&(v.choc?[['Kétofol','Non recommandé. Préférer la kétamine seule.',1]]:[
 ['Mélange 1:1 (seringue de 20 mL)','Propofol 100 mg (10 mL) + kétamine 100 mg (2 mL à 50 mg/mL) + 8 mL de NaCl = 5 mg/mL de chaque'],['Dose initiale 0,5 mg/kg de chaque',nb(v.poids*.1)+' mL IVL'],['Réinjections 0,25 mg/kg de chaque',nb(v.poids*.05)+' mL'],['Risques','Apnée, hypotension : O2, capnographie, BAVU prêt',1]])},
{id:'brule',n:'Remplissage du brûlé (adulte)',t:'brûlure SCB ringer percy',src:SC+'p.227-229',c:[P,{k:'scb',l:'Surface brûlée 2e et 3e degré (%)',max:100}],fiche:'brule',f:v=>{if(!v.poids||v.scb==null)return null;if(v.scb<=20)return[['SCB ≤ 20 %','Pas de remplissage spécifique du brûlé']];
 const ini=20*v.poids,r10=v.scb*10+(v.poids>80?Math.floor((v.poids-80)/10)*100:0),p=v.poids*v.scb;return[
 ['H0 à H1 : Ringer lactate 20 mL/kg',nb(ini,0)+' mL'],['H1 à H24, règle des 10',nb(r10,0)+' mL/h'],['Ou Percy, H1 à H8',nb(Math.max(0,2*p-ini)/7,0)+' mL/h'],
 ['Percy, H8 à H24',v.scb>50?nb(1.5*p/16,0)+' mL/h de Ringer + '+nb(.5*p,0)+' mL de PLYO en 16 h':nb(p/16,0)+' mL/h (si hémorragie associée contrôlée : 1,5 mL/kg/% + PLYO 0,5 mL/kg/%)'],
 ['Diurèse visée 0,5 à 1 mL/kg/h',ent(v.poids*.5,v.poids,0)+' mL/h ; adapter le débit de ± 20 %'],['H0','C’est l’heure de la brûlure, pas de la prise en charge',1],['Trauma crânien associé','NaCl 0,9 % au lieu du Ringer',1]]}},
{id:'alr',n:'Doses maximales d’anesthésique local',t:'bloc ALR ropivacaïne lidocaïne intralipide',src:SC+'p.182',c:[P],f:v=>v.poids&&[
 ['Ropivacaïne 3 mg/kg',nb(3*v.poids,0)+' mg (cumul des blocs : '+nb(4*v.poids,0)+' mg)'],['Lidocaïne adrénalinée 7 mg/kg',nb(7*v.poids,0)+' mg (cumul : '+nb(10*v.poids,0)+' mg)'],['Lidocaïne simple 5 mg/kg',nb(5*v.poids,0)+' mg (cumul : '+nb(10*v.poids,0)+' mg)'],
 ['Toxicité : Intralipide 20 % 3 mL/kg',nb(3*v.poids,0)+' mL en bolus, O2 pur, adrénaline par petites doses',1]]},
{id:'anaphylaxie',n:'Anaphylaxie',t:'adrénaline allergie',src:'SFMU 2016',c:[P,AGE],fiche:'anaphylaxie',f:v=>{if(!v.poids)return null;const e=v.age!=null&&v.age<15,d=Math.min(.5,.01*v.poids);return[
 ['Adrénaline IM, cuisse, 1 mg/mL pur',nb(d,2)+' mg = '+nb(d,2)+' mL ; répéter après 5 à 10 min si besoin'],['Remplissage 20 mL/kg',nb(20*v.poids,0)+' mL, dont '+ent(5*v.poids,10*v.poids,0)+' mL en 5 min'],
 ['Formes réfractaires, patient scopé',e?'IVD 1 µg/kg = '+nb(v.poids,0)+' µg, répétable après 1 à 2 min':'IVD 50 µg (1 mg dans 20 mL : 1 mL), répétable après 1 à 2 min'],['IVSE',e?'0,1 µg/kg/min':'0,05 à 0,1 µg/kg/min'],['Priorité','Corticoïdes et antihistaminiques ne remplacent pas l’adrénaline',1]]}},
{id:'pediatrie',n:'Doses d’urgence de l’enfant',t:'pédiatrie adrénaline choc exacyl',src:'Necker-SAMU-SFMU 2016, SMUR Dijon 2021, RCUK 2025',c:[P,AGE],fiche:'enfant',f:v=>{if(!v.poids)return null;const w=v.poids,p=[];
 p.push(['Arrêt : adrénaline 10 µg/kg IV/IO',nb(Math.min(1,.01*w),2)+' mg = '+nb(Math.min(10,.1*w))+' mL à 0,1 mg/mL, toutes les 3 à 5 min'],['Défibrillation 4 J/kg',nb(4*w,0)+' J (sans dépasser l’énergie adulte)'],['Amiodarone 5 mg/kg après le 3e choc',nb(Math.min(300,5*w),0)+' mg'],
 ['Remplissage 10 à 20 mL/kg',ent(10*w,20*w,0)+' mL sur 20 à 30 min, réévaluer'],['Transfusion : CGR 10 mL/kg',nb(10*w,0)+' mL'],['Exacyl',w>30?'1 g en 20 min':ent(10*w,15*w,0)+' mg en 20 min (10 mg/kg pour Necker, 15 pour Dijon)'],
 ['Hypoglycémie : G10 % 2 mL/kg',nb(2*w,0)+' mL'],['Convulsion : midazolam 0,1 à 0,2 mg/kg',ent(Math.min(10,.1*w),Math.min(10,.2*w))+' mg IV lente (fiche NRBC SFMU)'],
 ['Kétamine antalgique 0,15 mg/kg',nb(.15*w)+' mg toutes les 2 min, max '+nb(.6*w)+' mg'],['Morphine titrée 0,05 mg/kg',nb(Math.min(3,.05*w),2)+' mg, puis 0,025 mg/kg toutes les 5 min'],['Paracétamol',nb((w<10?7.5:15)*Math.min(w,66),0)+' mg IV toutes les 6 h']);
 if(v.age!=null){p.push(['PAM visée',(v.age<2?'> 45':'> 55')+' mmHg ; si trauma crânien '+(v.age<2?'> 55':'> 65')]);if(v.age>=1&&v.age<=10)p.push(['Hypotension si PAS <',nb(70+2*v.age,0)+' mmHg'])}return p}},
{id:'isrped',n:'Intubation séquence rapide (enfant)',t:'pédiatrie ISR sonde',src:'Necker-SAMU-SFMU 2016, SMUR Dijon 2021',c:[P,AGE],fiche:'enfant',f:v=>{if(!v.poids||v.age==null)return null;const w=v.poids,a=v.age,s=Math.min(8,sonde(a));return[
 ['Kétamine 3 à 5 mg/kg',ent(3*w,5*w,0)+' mg (réduire en cas de choc)'],['Ou étomidate 0,5 mg/kg',a>2?nb(.5*w)+' mg':'Réservé aux plus de 2 ans',a<=2],['Suxaméthonium '+(a<2?2:1)+' mg/kg',nb((a<2?2:1)*w,0)+' mg'],
 ['Sonde (diamètre interne)',nb(Math.round(s*2)/2)+' mm ; préparer ± 0,5'],['Repère à l’arcade',a<.5?'10-11 cm':a<2?'11-12 cm':a<4?'12-13 cm':a<6?'13-14 cm':a<8?'15-16 cm':'≈ 3 × diamètre ('+nb(3*s,0)+' cm)'],
 ['Entretien : midazolam',ent(.05*w,.1*w)+' mg/h'],['Entretien : sufentanil 0,2 à 0,5 µg/kg/h',ent(.2*w,.5*w)+' µg/h']]}},
{id:'nrbc',n:'Antidotes : neurotoxiques et cyanure',t:'organophosphoré atropine pralidoxime cyanokit NRBC',src:'Fiche NRC SFMU 07/2024 ; Cyanokit : SC p.222, enfant : '+AV,c:[P,AGE],fiche:'neurotox',f:v=>{if(!v.poids)return null;const w=v.poids,e=v.age!=null&&v.age<15;return[
 ['Atropine IV lente',e?ent(Math.min(2,.05*w),Math.min(2,.1*w),2)+' mg':'2 mg','' ],['Répéter','Toutes les 5 à 10 min jusqu’à assèchement des sécrétions'],['Pralidoxime IV en 15 min',e?ent(Math.min(2000,20*w),Math.min(2000,40*w),0)+' mg':'1 à 2 g'],
 ['Convulsions : midazolam',e?ent(Math.min(10,.1*w),Math.min(10,.2*w))+' mg':'5 à 10 mg IV lente'],['Cyanure : hydroxocobalamine',e?nb(Math.min(5000,70*w),0)+' mg (70 mg/kg)':'5 g IVL']]}},
{id:'pse',n:'PSE : débit et vérification',t:'pousse seringue vérification',src:'Calcul',c:[{...P,opt:1},{k:'mg',l:'Quantité dans la seringue (mg)',max:1e5},{k:'vol',l:'Volume total (mL)',max:1000},{k:'dose',l:'Dose voulue (facultatif)',max:1e5,opt:1},{k:'u',l:'Unité',s:['µg/kg/min','mg/kg/h','µg/kg/h','mg/h']},{k:'debit',l:'Ou débit affiché (mL/h)',max:1500,opt:1}],f:v=>{
 if(!v.mg||!v.vol)return null;const u=v.u||'µg/kg/min',c=v.mg/v.vol,kg=u.includes('/kg');if(kg&&!v.poids)return[['Poids','Nécessaire pour cette unité',1]];
 const fac={'µg/kg/min':.06*v.poids,'mg/kg/h':v.poids,'µg/kg/h':v.poids/1000,'mg/h':1}[u],r=[['Concentration',nb(c,3)+' mg/mL']];if(v.dose)r.push(['Débit à régler',nb(v.dose*fac/c,1)+' mL/h']);if(v.debit){r.push(['Dose réellement délivrée',nb(v.debit*c/fac,3)+' '+u]);r.push(['Autonomie de la seringue',nb(v.vol/v.debit,1)+' h'])}return r}},
{id:'perfusion',n:'Débit de perfusion',t:'gouttes',src:'Calcul (20 gouttes/mL)',c:[{k:'vol',l:'Volume (mL)',max:1e4},{k:'min',l:'Durée (min)',max:1e4}],f:v=>v.vol&&v.min&&[['Débit',nb(v.vol/v.min*60,0)+' mL/h'],['Gouttes',nb(v.vol/v.min*20,0)+' /min, soit '+nb(v.vol/v.min*5,1)+' en 15 s']]},
{id:'o2',n:'Autonomie en oxygène',t:'bouteille',src:'Calcul, réserve de 10 % déduite',c:[{k:'vol',l:'Contenance de la bouteille (L)',max:60},{k:'bar',l:'Pression (bar)',max:300},{k:'debit',l:'Débit ou consommation (L/min)',max:200}],f:v=>v.vol&&v.bar&&v.debit&&(m=>[['Oxygène utilisable',nb(v.vol*v.bar*.9,0)+' L'],['Autonomie',Math.floor(m/60)+' h '+String(Math.floor(m%60)).padStart(2,'0')+' min']])(v.vol*v.bar*.9/v.debit)},
{id:'grossesse',n:'Calendrier de grossesse',t:'terme SA DDR',src:'Terme français à 41 SA',c:[{k:'ddr',l:'Date des dernières règles',d:1}],f:v=>{if(!v.ddr)return null;const d=new Date(v.ddr+'T12:00'),j=Math.floor((Date.now()-d)/864e5);if(j<0||j>330)return[['Date','Impossible',1]];const D=x=>new Date(+d+x*864e5).toLocaleDateString('fr-FR');return[['Terme actuel',Math.floor(j/7)+' SA + '+j%7+' j'],['Début de grossesse estimé',D(14)],['37 SA',D(259)],['Terme prévu (41 SA)',D(287)],['Seuils',j<154?'Avant 22 SA':j<231?'Avant 33 SA : grande prématurité':j<259?'Avant 37 SA : prématurité':'À terme']]}},
{id:'pa',n:'Objectifs tensionnels',t:'PAS PAM tension',src:SC+'p.121, 145, 229 ; obstétrique : RPP 2022 ; AVC : HAS',c:[],f:()=>[['Choc hémorragique','PAS 80-90 (PAM 50-60)'],['Trauma crânien ou médullaire','PAS 110-120 (PAM 80-90)'],['Brûlé','PAM ≥ 65'],['Enfant < 2 ans','PAM > 45 ; trauma crânien > 55'],['Enfant > 2 ans','PAM > 55 ; trauma crânien > 65'],['Femme enceinte','Traiter si PAS ≥ 160 ou PAD ≥ 110 plus de 15 min'],['AVC ischémique','≤ 220/120'],['AVC hémorragique, ou avant thrombolyse','≤ 185/110'],['Après arrêt cardiaque','PAS > 100 ou PAM > 60-65'],['Sepsis','PAM 65 (60-65 après 65 ans)']]},
];
if(typeof module!=='undefined')module.exports={trier,parcours,mgap,batt,qsofa,gcsDe,lb,LB,SCORES,CALCULS,sonde,kIN,kPulv,nb};
