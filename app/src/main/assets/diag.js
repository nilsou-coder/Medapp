// Diagnostics à évoquer. Connaissances générales, NON validées : le moteur évoque, il ne tranche pas.
// Un élément « a|b » compte une fois. # = déduit des constantes, du triage, du schéma corporel ou du mécanisme.
const SIGNES={
M:['Saignement actif','Douleur du bassin','Saignement vaginal','Hématémèse ou méléna'],
A:['Stridor','Voix rauque','Suies ou visage brûlé','Œdème du visage','Encombrement','Suffocation en mangeant'],
R:['Dyspnée','Murmure aboli','Emphysème sous-cutané','Jugulaires gonflées','Sibilants','Crépitants','Orthopnée','Hémoptysie','Matité','Volet thoracique','Toux et crachats'],
C:['Pouls radial absent','Pâleur','Marbrures','Sueurs','Douleur thoracique','Irradiation bras ou mâchoire','Douleur abdominale','Défense abdominale','Pouls ou PA asymétriques','Mollet douloureux','Urticaire','Malaise','Palpitations','Douleur lombaire'],
H:['Trouble de conscience','Convulsions','Agitation','Déficit d’un côté','Paralysie faciale','Trouble de la parole','Déficit des jambes ou des 4 membres','Douleur du rachis','Céphalée brutale','Raideur de nuque','Vomissements','Frissons','Trouble visuel','Otorragie ou ecchymose des yeux','Rigidité ou clonus'],
E:['Explosion','Incendie ou fumées','Ensevelissement','Allergène probable','Toxique ou médicaments','Grossesse','Contractions','Envie de pousser','Perte des eaux','Accouchement récent','Purpura','Hypersalivation','Fasciculations','Membre tendu','Urines foncées','Soif et polyurie','Peau sèche et chaude','Vésicules ou larmoiement','Piqûre ou morsure','Électrisation','Noyade','Dialyse ou insuffisance rénale']};
const RESP='Dyspnée|#polypnee|#desat',CONS='Trouble de conscience|#conscience',CHOC2='#hypotension|Pouls radial absent|Marbrures';
// n nom, v vital, cle : au moins un requis, s éléments, f fiches, les : diagnostic ajouté si retenu
const DIAGS=[
{n:'Pneumothorax compressif',v:1,cle:'Murmure aboli|Emphysème sous-cutané|Jugulaires gonflées|#thorax',s:[RESP,'Murmure aboli','Emphysème sous-cutané','Jugulaires gonflées',CHOC2,'#thorax'],f:['exsufflation','thoracostomie','thoraxt']},
{n:'Hémothorax',v:1,cle:'Matité|#thorax',s:['Murmure aboli','Matité',RESP,CHOC2,'#thorax'],f:['drain','choc'],min:3},
{n:'Tamponnade',v:1,cle:'Jugulaires gonflées',s:['Jugulaires gonflées',CHOC2,'#thorax','Douleur thoracique'],f:['choc','act'],min:3},
{n:'Choc hémorragique',v:1,cle:'Saignement actif|Saignement vaginal|Hématémèse ou méléna|Douleur du bassin|Défense abdominale|#penetrant|#energie|#hemorragie',s:[CHOC2,'#indice','Pâleur','Saignement actif|Saignement vaginal|Hématémèse ou méléna|#hemorragie','Douleur du bassin|Défense abdominale','#penetrant|#energie'],f:['choc','exacyl','transfusion']},
{n:'Fracture du bassin',v:1,cle:'Douleur du bassin|#bassin',s:['Douleur du bassin|#bassin','#energie',CHOC2],f:['ceinture'],les:'Bassin'},
{n:'Hémorragie abdominale',v:1,cle:'Défense abdominale|#abdomen',s:['Défense abdominale|Douleur abdominale','#abdomen','#penetrant|#energie',CHOC2,'Pâleur'],f:['choc','transfusion'],les:'Abdomen',min:3},
{n:'Traumatisme crânien grave',v:1,cle:'#energie|#tete|#penetrant',s:['#coma',CONS,'#anisocorie|#mydriase','Vomissements','Convulsions','#tete','#energie'],f:['tc'],les:'Traumatisme crânien'},
{n:'Lésion médullaire',v:1,cle:'Déficit des jambes ou des 4 membres',s:['Déficit des jambes ou des 4 membres','Douleur du rachis','#energie|#penetrant','#hypotension','#bradycardie'],f:['rachis'],les:'Rachis / moelle'},
{n:'Inhalation, brûlure des voies aériennes',v:1,cle:'Suies ou visage brûlé|Voix rauque|Stridor',s:['Suies ou visage brûlé','Voix rauque|Stridor','Incendie ou fumées',RESP,'#brulure'],f:['brule','iot'],les:'Brûlure'},
{n:'Intoxication aux fumées, CO ou cyanure',v:1,cle:'Incendie ou fumées',s:['Incendie ou fumées',CONS,CHOC2,'Suies ou visage brûlé','Vomissements','Convulsions'],f:['toxindus','co'],les:'Intoxication / NRBC'},
{n:'Blast pulmonaire',v:1,cle:'Explosion',s:['Explosion',RESP,'Hémoptysie','Douleur thoracique'],f:['blast','respi'],les:'Blast'},
{n:'Crush syndrome',v:1,cle:'Ensevelissement',s:['Ensevelissement','Membre tendu','Urines foncées','#bradycardie'],f:['crush','hyperk'],les:'Crush'},
{n:'Anaphylaxie',v:1,cle:'Urticaire|Œdème du visage|Allergène probable',s:['Urticaire','Œdème du visage|Stridor','Allergène probable','Sibilants|'+RESP,CHOC2+'|Malaise','Vomissements|Douleur abdominale'],f:['anaphylaxie']},
{n:'Syndrome coronarien aigu',v:1,cle:'Douleur thoracique',s:['Douleur thoracique','Irradiation bras ou mâchoire','Sueurs','Vomissements','Malaise'],f:['sca'],les:'Douleur thoracique',nt:1},
{n:'Dissection aortique',v:1,cle:'Pouls ou PA asymétriques',s:['Pouls ou PA asymétriques','Douleur thoracique','Déficit d’un côté|Déficit des jambes ou des 4 membres','Malaise'],f:['dissection'],les:'Douleur thoracique',nt:1},
{n:'Embolie pulmonaire',v:1,cle:RESP+'|Malaise',s:[RESP,'Douleur thoracique','Mollet douloureux','Hémoptysie','#tachycardie','Malaise','Jugulaires gonflées'],f:['ep'],nt:1,min:3},
{n:'OAP',v:1,cle:'Crépitants|Orthopnée',s:['Crépitants','Orthopnée',RESP,'#hta','Sueurs'],f:['oap'],nt:1},
{n:'Asthme aigu',v:1,cle:'Sibilants',s:['Sibilants',RESP,'#atcdasthme','Agitation'],f:['asthme'],les:'Asthme',nt:1},
{n:'AVC',v:1,cle:'Déficit d’un côté|Paralysie faciale|Trouble de la parole',s:['Déficit d’un côté','Paralysie faciale','Trouble de la parole','Trouble visuel'],f:['avc'],nt:1},
{n:'Hémorragie méningée',v:1,cle:'Céphalée brutale',s:['Céphalée brutale','Raideur de nuque','Vomissements',CONS,'Convulsions'],f:['avc','cephalee'],nt:1},
{n:'Hypoglycémie',v:1,cle:'#hypoglycemie',s:['#hypoglycemie',CONS,'Sueurs','Convulsions','Agitation','Déficit d’un côté'],f:['hypogly'],les:null,min:1},
{n:'État de mal épileptique',v:1,cle:'Convulsions',s:['Convulsions',CONS],f:['epilepsie'],les:'Convulsions'},
{n:'Purpura fulminans, méningite',v:1,cle:'Purpura|Raideur de nuque',s:['Purpura','#fievre|Frissons','Raideur de nuque',CONS,CHOC2],f:['sepsis'],les:'Sepsis'},
{n:'Sepsis',v:1,cle:'#fievre|Frissons',s:['#fievre|Frissons',CHOC2,RESP,CONS],f:['sepsis']},
{n:'Coup de chaleur',v:1,cle:'#hyperthermie',s:['#hyperthermie',CONS+'|Agitation|Convulsions'],f:['noyade','chaleur'],les:'Noyade / exposition'},
{n:'Hypothermie',cle:'#froid',s:['#froid',CONS,'#bradycardie'],f:['hypothermie'],les:'Noyade / exposition',min:1},
{n:'Surdosage en opioïdes',v:1,cle:'#myosis|#bradypnee',s:['#myosis','#bradypnee',CONS,'Toxique ou médicaments'],f:['toxidromes'],les:'Intoxication / NRBC'},
{n:'Neurotoxique, organophosphoré',v:1,cle:'Hypersalivation|Fasciculations',s:['#myosis','Hypersalivation','Fasciculations','Crépitants|Encombrement','Convulsions','Toxique ou médicaments','Vomissements'],f:['neurotox'],les:'Intoxication / NRBC'},
{n:'Toxidrome anticholinergique',v:1,cle:'Peau sèche et chaude',s:['Peau sèche et chaude','#mydriase','Agitation','#tachycardie','#fievre','Convulsions','Toxique ou médicaments'],f:['toxidromes'],les:'Intoxication / NRBC'},
{n:'Toxidrome adrénergique',v:1,cle:'#mydriase|Toxique ou médicaments',s:['#mydriase','Agitation','#tachycardie','#hta','#fievre','Sueurs','Convulsions','Toxique ou médicaments'],f:['toxidromes'],les:'Intoxication / NRBC',min:3},
{n:'Syndrome sérotoninergique',v:1,cle:'Rigidité ou clonus',s:['Rigidité ou clonus','Agitation','#fievre','Sueurs','#tachycardie','Toxique ou médicaments'],f:['toxidromes'],les:'Intoxication / NRBC'},
{n:'Vésicant ou irritant',cle:'Vésicules ou larmoiement',s:['Vésicules ou larmoiement','Toxique ou médicaments',RESP,'Voix rauque'],f:['toxindus'],les:'Intoxication / NRBC'},
{n:'Volet thoracique, contusion pulmonaire',v:1,cle:'Volet thoracique',s:['Volet thoracique',RESP,'#energie','#thorax','Emphysème sous-cutané'],f:['respi','ventilation'],les:'Plaie du thorax'},
{n:'Pneumothorax spontané',cle:'Murmure aboli',s:['Murmure aboli','Douleur thoracique',RESP],f:['exsufflation','respi'],nt:1},
{n:'Fracture de la base du crâne',v:1,cle:'Otorragie ou ecchymose des yeux',s:['Otorragie ou ecchymose des yeux',CONS,'#energie','#tete','Vomissements'],f:['tc'],les:'Traumatisme crânien'},
{n:'Engagement cérébral',v:1,cle:'#anisocorie|#mydriase',s:['#anisocorie|#mydriase','#coma','#hta','#bradycardie','Vomissements'],f:['tc'],les:'Traumatisme crânien'},
{n:'Syndrome des loges',cle:'Membre tendu',s:['Membre tendu','Déficit d’un côté','#fracture','Ensevelissement'],f:['crush','fracture'],les:'Fracture'},
{n:'Choc cardiogénique',v:1,cle:'Crépitants|Jugulaires gonflées',s:[CHOC2,'Crépitants','Jugulaires gonflées','Douleur thoracique','Orthopnée'],f:['oap','sca'],les:'OAP',nt:1,min:3},
{n:'Tachycardie mal tolérée',v:1,cle:'#tachy150',s:['#tachy150','Palpitations',CHOC2+'|Malaise','Douleur thoracique',CONS],f:['rythme'],nt:1},
{n:'Bradycardie mal tolérée',v:1,cle:'#bradycardie',s:['#bradycardie',CHOC2+'|Malaise',CONS,'Douleur thoracique'],f:['rythme'],nt:1},
{n:'Hyperkaliémie',v:1,cle:'Dialyse ou insuffisance rénale|Ensevelissement',s:['Dialyse ou insuffisance rénale','#bradycardie','Malaise','Urines foncées','Ensevelissement'],f:['hyperk']},
{n:'Pneumopathie',cle:'Toux et crachats',s:['Toux et crachats','#fievre|Frissons',RESP,'Crépitants','Douleur thoracique'],f:['sepsis'],les:'Sepsis',nt:1},
{n:'Exacerbation de BPCO',v:1,cle:'#bpco',s:['#bpco',RESP,'Sibilants','Toux et crachats'],f:['asthme'],les:'Asthme',nt:1},
{n:'Corps étranger',v:1,cle:'Suffocation en mangeant',s:['Suffocation en mangeant','Stridor',RESP,'Agitation'],f:['etouffement','laryngite'],les:'Voies aériennes'},
{n:'Acidocétose',v:1,cle:'Soif et polyurie|#hyperglycemie',s:['Soif et polyurie','#hyperglycemie','Vomissements|Douleur abdominale','#polypnee|Dyspnée',CONS],f:['acidocetose'],nt:1},
{n:'Hémorragie digestive',v:1,cle:'Hématémèse ou méléna',s:['Hématémèse ou méléna',CHOC2,'#indice','Malaise','Pâleur','Douleur abdominale'],f:['abdo','choc'],nt:1},
{n:'Rupture d’anévrisme de l’aorte',v:1,cle:'Douleur lombaire|Douleur abdominale',s:['Douleur lombaire|Douleur abdominale','#age60',CHOC2,'Malaise','Pâleur'],f:['abdo','transfusion'],nt:1,min:3},
{n:'Péritonite',v:1,cle:'Défense abdominale',s:['Défense abdominale','#fievre|Frissons','Vomissements','Douleur abdominale'],f:['abdo'],les:'Abdomen',nt:1},
{n:'Hématome rétroplacentaire',v:1,cle:'Grossesse',s:['Grossesse','Douleur abdominale|Contractions','Saignement vaginal',CHOC2,'#hta'],f:['eclampsie','choc'],min:3},
{n:'Envenimation',cle:'Piqûre ou morsure',s:['Piqûre ou morsure','Œdème du visage|Urticaire',CHOC2,'Membre tendu','Vomissements'],f:['anaphylaxie','vipere']},
{n:'Électrisation grave',v:1,cle:'Électrisation',s:['Électrisation',CONS,'#brulure','Palpitations|#tachycardie|#bradycardie','Urines foncées'],f:['noyade','electro'],les:'Noyade / exposition'},
{n:'Noyade avec atteinte pulmonaire',v:1,cle:'Noyade',s:['Noyade',RESP,'Crépitants',CONS,'#froid'],f:['noyade'],les:'Noyade / exposition'},
{n:'Éclampsie ou prééclampsie',v:1,cle:'Grossesse|Accouchement récent',s:['Grossesse|Accouchement récent','Convulsions','#hta','Céphalée brutale','Trouble visuel'],f:['eclampsie'],les:'Éclampsie'},
{n:'Accouchement imminent',v:1,cle:'Contractions|Envie de pousser|Perte des eaux',s:['Grossesse','Contractions','Envie de pousser','Perte des eaux'],f:['accouchement','nouveaune'],les:'Accouchement'},
{n:'Hémorragie de la délivrance',v:1,cle:'Accouchement récent',s:['Accouchement récent','Saignement vaginal',CHOC2,'#indice'],f:['delivrance']},
{n:'Grossesse extra-utérine rompue',v:1,cle:'Douleur abdominale|Défense abdominale',s:['#femme','Douleur abdominale|Défense abdominale','Saignement vaginal','Malaise',CHOC2],f:['abdo','choc'],nt:1,min:3},
];
const LIB={hypotension:'PAS basse',indice:'indice de choc ≥ 1',tachycardie:'tachycardie',bradycardie:'bradycardie',polypnee:'FR élevée',bradypnee:'FR basse',desat:'SpO2 basse',conscience:'Glasgow < 15',coma:'Glasgow ≤ 8',fievre:'fièvre',hyperthermie:'T ≥ 40 °C',froid:'T < 35 °C',hypoglycemie:'glycémie basse',hta:'HTA',myosis:'myosis',mydriase:'mydriase',anisocorie:'anisocorie',thorax:'lésion du thorax',abdomen:'lésion de l’abdomen',bassin:'lésion du bassin',tete:'lésion de la tête',brulure:'brûlure',hemorragie:'hémorragie',penetrant:'pénétrant',energie:'haute énergie',tachy150:'FC > 150',hyperglycemie:'glycémie ≥ 2,5 g/L',bpco:'BPCO connue',age60:'60 ans ou plus',fracture:'fracture',femme:'femme en âge de procréer',atcdasthme:'asthme connu'};
const lib=x=>x[0]==='#'?LIB[x.slice(1)]:x.toLowerCase();
// P : ensemble des éléments présents. trauma masque les diagnostics purement médicaux (nt), sauf signe-clé seul à 3 éléments
function evoquer(P,ecartes=[],trauma=false){const a=e=>e.split('|').find(x=>P.has(x));
 return DIAGS.filter(d=>!ecartes.includes(d.n)&&a(d.cle)).map(d=>{const ok=d.s.map(a).filter(Boolean),manque=d.s.filter(e=>!a(e)).flatMap(e=>e.split('|').filter(x=>x[0]!=='#').slice(0,1));return{...d,ok:[...new Set(ok)],manque}})
 .filter(d=>d.ok.length>=(d.min||2)+(trauma&&d.nt?1:0)).sort((x,y)=>(y.ok.length/y.s.length+y.ok.length*.25+(y.v?.6:0))-(x.ok.length/x.s.length+x.ok.length*.25+(x.v?.6:0)))}
if(typeof module!=='undefined')module.exports={SIGNES,DIAGS,LIB,evoquer};
