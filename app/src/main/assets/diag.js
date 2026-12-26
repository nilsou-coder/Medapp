// Diagnostics à évoquer. Connaissances générales, NON validées : le moteur évoque, il ne tranche pas.
// Un élément « a|b » compte une fois. # = déduit des constantes, du triage, du schéma corporel ou du mécanisme.
const SIGNES={
M:['Saignement actif','Douleur du bassin','Saignement vaginal','Hématémèse ou méléna'],
A:['Stridor','Voix rauque','Suies ou visage brûlé','Œdème du visage','Encombrement'],
R:['Dyspnée','Murmure aboli','Emphysème sous-cutané','Jugulaires gonflées','Sibilants','Crépitants','Orthopnée','Hémoptysie','Matité'],
C:['Pouls radial absent','Pâleur','Marbrures','Sueurs','Douleur thoracique','Irradiation bras ou mâchoire','Douleur abdominale','Défense abdominale','Pouls ou PA asymétriques','Mollet douloureux','Urticaire','Malaise'],
H:['Trouble de conscience','Convulsions','Agitation','Déficit d’un côté','Paralysie faciale','Trouble de la parole','Déficit des jambes ou des 4 membres','Douleur du rachis','Céphalée brutale','Raideur de nuque','Vomissements','Frissons','Trouble visuel'],
E:['Explosion','Incendie ou fumées','Ensevelissement','Allergène probable','Toxique ou médicaments','Grossesse','Contractions','Envie de pousser','Perte des eaux','Accouchement récent','Purpura','Hypersalivation','Fasciculations','Membre tendu','Urines foncées']};
const RESP='Dyspnée|#polypnee|#desat',CONS='Trouble de conscience|#conscience',CHOC2='#hypotension|Pouls radial absent|Marbrures';
// n nom, v vital, cle : au moins un requis, s éléments, f fiches, les : diagnostic ajouté si retenu
const DIAGS=[
{n:'Pneumothorax compressif',v:1,cle:'Murmure aboli|Emphysème sous-cutané|Jugulaires gonflées|#thorax',s:[RESP,'Murmure aboli','Emphysème sous-cutané','Jugulaires gonflées',CHOC2,'#thorax'],f:['exsufflation','thoracostomie']},
{n:'Hémothorax',v:1,cle:'Matité|#thorax',s:['Murmure aboli','Matité',RESP,CHOC2,'#thorax'],f:['drain','choc'],min:3},
{n:'Tamponnade',v:1,cle:'Jugulaires gonflées',s:['Jugulaires gonflées',CHOC2,'#thorax','Douleur thoracique'],f:['choc','act'],min:3},
{n:'Choc hémorragique',v:1,cle:'Saignement actif|Saignement vaginal|Hématémèse ou méléna|Douleur du bassin|Défense abdominale|#penetrant|#energie|#hemorragie',s:[CHOC2,'#indice','Pâleur','Saignement actif|Saignement vaginal|Hématémèse ou méléna|#hemorragie','Douleur du bassin|Défense abdominale','#penetrant|#energie'],f:['choc','exacyl','transfusion']},
{n:'Fracture du bassin',v:1,cle:'Douleur du bassin|#bassin',s:['Douleur du bassin|#bassin','#energie',CHOC2],f:['ceinture'],les:'Bassin'},
{n:'Hémorragie abdominale',v:1,cle:'Défense abdominale|#abdomen',s:['Défense abdominale|Douleur abdominale','#abdomen','#penetrant|#energie',CHOC2,'Pâleur'],f:['choc','transfusion'],les:'Abdomen',min:3},
{n:'Traumatisme crânien grave',v:1,cle:'#energie|#tete|#penetrant',s:['#coma',CONS,'#anisocorie|#mydriase','Vomissements','Convulsions','#tete','#energie'],f:['tc'],les:'Traumatisme crânien'},
{n:'Lésion médullaire',v:1,cle:'Déficit des jambes ou des 4 membres',s:['Déficit des jambes ou des 4 membres','Douleur du rachis','#energie|#penetrant','#hypotension','#bradycardie'],f:['rachis'],les:'Rachis / moelle'},
{n:'Inhalation, brûlure des voies aériennes',v:1,cle:'Suies ou visage brûlé|Voix rauque|Stridor',s:['Suies ou visage brûlé','Voix rauque|Stridor','Incendie ou fumées',RESP,'#brulure'],f:['brule','iot'],les:'Brûlure'},
{n:'Intoxication aux fumées, CO ou cyanure',v:1,cle:'Incendie ou fumées',s:['Incendie ou fumées',CONS,CHOC2,'Suies ou visage brûlé','Vomissements','Convulsions'],f:['toxindus'],les:'Intoxication / NRBC'},
{n:'Blast pulmonaire',v:1,cle:'Explosion',s:['Explosion',RESP,'Hémoptysie','Douleur thoracique'],f:['blast','respi'],les:'Blast'},
{n:'Crush syndrome ou syndrome des loges',cle:'Ensevelissement|Membre tendu',s:['Ensevelissement','Membre tendu','Urines foncées','Déficit d’un côté'],f:['crush'],les:'Crush'},
{n:'Anaphylaxie',v:1,cle:'Urticaire|Œdème du visage|Allergène probable',s:['Urticaire','Œdème du visage|Stridor','Allergène probable','Sibilants|'+RESP,CHOC2+'|Malaise','Vomissements|Douleur abdominale'],f:['anaphylaxie']},
{n:'Syndrome coronarien aigu',v:1,cle:'Douleur thoracique',s:['Douleur thoracique','Irradiation bras ou mâchoire','Sueurs','Vomissements','Malaise'],f:['sca'],les:'Douleur thoracique',nt:1},
{n:'Dissection aortique',v:1,cle:'Pouls ou PA asymétriques',s:['Pouls ou PA asymétriques','Douleur thoracique','Déficit d’un côté|Déficit des jambes ou des 4 membres','Malaise'],f:['sca'],les:'Douleur thoracique',nt:1},
{n:'Embolie pulmonaire',v:1,cle:RESP+'|Malaise',s:[RESP,'Douleur thoracique','Mollet douloureux','Hémoptysie','#tachycardie','Malaise','Jugulaires gonflées'],f:[],nt:1,min:3},
{n:'OAP',v:1,cle:'Crépitants|Orthopnée',s:['Crépitants','Orthopnée',RESP,'#hta','Sueurs'],f:['oap'],nt:1},
{n:'Asthme aigu',v:1,cle:'Sibilants',s:['Sibilants',RESP,'#atcdasthme','Agitation'],f:['asthme'],les:'Asthme',nt:1},
{n:'AVC',v:1,cle:'Déficit d’un côté|Paralysie faciale|Trouble de la parole',s:['Déficit d’un côté','Paralysie faciale','Trouble de la parole','Trouble visuel'],f:['avc'],nt:1},
{n:'Hémorragie méningée',v:1,cle:'Céphalée brutale',s:['Céphalée brutale','Raideur de nuque','Vomissements',CONS,'Convulsions'],f:['avc'],nt:1},
{n:'Hypoglycémie',v:1,cle:'#hypoglycemie',s:['#hypoglycemie',CONS,'Sueurs','Convulsions','Agitation','Déficit d’un côté'],f:[],les:null,min:1},
{n:'État de mal épileptique',v:1,cle:'Convulsions',s:['Convulsions',CONS],f:['epilepsie'],les:'Convulsions'},
{n:'Purpura fulminans, méningite',v:1,cle:'Purpura|Raideur de nuque',s:['Purpura','#fievre|Frissons','Raideur de nuque',CONS,CHOC2],f:['sepsis'],les:'Sepsis'},
{n:'Sepsis',v:1,cle:'#fievre|Frissons',s:['#fievre|Frissons',CHOC2,RESP,CONS],f:['sepsis']},
{n:'Coup de chaleur',v:1,cle:'#hyperthermie',s:['#hyperthermie',CONS+'|Agitation|Convulsions'],f:['noyade'],les:'Noyade / exposition'},
{n:'Hypothermie',cle:'#froid',s:['#froid',CONS,'#bradycardie'],f:['hypothermie'],les:'Noyade / exposition',min:1},
{n:'Surdosage en opioïdes',v:1,cle:'#myosis|#bradypnee',s:['#myosis','#bradypnee',CONS,'Toxique ou médicaments'],f:['toxidromes'],les:'Intoxication / NRBC'},
{n:'Neurotoxique, organophosphoré',v:1,cle:'Hypersalivation|Fasciculations',s:['#myosis','Hypersalivation','Fasciculations','Crépitants|Encombrement','Convulsions','Toxique ou médicaments','Vomissements'],f:['neurotox'],les:'Intoxication / NRBC'},
{n:'Toxidrome adrénergique, anticholinergique ou sérotoninergique',cle:'#mydriase|Toxique ou médicaments',s:['#mydriase','Agitation','#tachycardie','#fievre','Sueurs','Convulsions','Toxique ou médicaments'],f:['toxidromes'],les:'Intoxication / NRBC',min:3},
{n:'Éclampsie ou prééclampsie',v:1,cle:'Grossesse|Accouchement récent',s:['Grossesse|Accouchement récent','Convulsions','#hta','Céphalée brutale','Trouble visuel'],f:['eclampsie'],les:'Éclampsie'},
{n:'Accouchement imminent',v:1,cle:'Contractions|Envie de pousser|Perte des eaux',s:['Grossesse','Contractions','Envie de pousser','Perte des eaux'],f:['accouchement','nouveaune'],les:'Accouchement'},
{n:'Hémorragie de la délivrance',v:1,cle:'Accouchement récent',s:['Accouchement récent','Saignement vaginal',CHOC2,'#indice'],f:['delivrance']},
{n:'Grossesse extra-utérine rompue',v:1,cle:'Douleur abdominale|Défense abdominale',s:['#femme','Douleur abdominale|Défense abdominale','Saignement vaginal','Malaise',CHOC2],f:['choc'],nt:1,min:3},
];
const LIB={hypotension:'PAS basse',indice:'indice de choc ≥ 1',tachycardie:'tachycardie',bradycardie:'bradycardie',polypnee:'FR élevée',bradypnee:'FR basse',desat:'SpO2 basse',conscience:'Glasgow < 15',coma:'Glasgow ≤ 8',fievre:'fièvre',hyperthermie:'T ≥ 40 °C',froid:'T < 35 °C',hypoglycemie:'glycémie basse',hta:'HTA',myosis:'myosis',mydriase:'mydriase',anisocorie:'anisocorie',thorax:'lésion du thorax',abdomen:'lésion de l’abdomen',bassin:'lésion du bassin',tete:'lésion de la tête',brulure:'brûlure',hemorragie:'hémorragie',penetrant:'pénétrant',energie:'haute énergie',femme:'femme en âge de procréer',atcdasthme:'asthme connu'};
const lib=x=>x[0]==='#'?LIB[x.slice(1)]:x.toLowerCase();
// P : ensemble des éléments présents. trauma masque les diagnostics purement médicaux (nt), sauf signe-clé seul à 3 éléments
function evoquer(P,ecartes=[],trauma=false){const a=e=>e.split('|').find(x=>P.has(x));
 return DIAGS.filter(d=>!ecartes.includes(d.n)&&a(d.cle)).map(d=>{const ok=d.s.map(a).filter(Boolean),manque=d.s.filter(e=>!a(e)).flatMap(e=>e.split('|').filter(x=>x[0]!=='#').slice(0,1));return{...d,ok:[...new Set(ok)],manque}})
 .filter(d=>d.ok.length>=(d.min||2)+(trauma&&d.nt?1:0)).sort((x,y)=>(y.ok.length/y.s.length+y.ok.length*.25+(y.v?.1:0))-(x.ok.length/x.s.length+x.ok.length*.25+(x.v?.1:0)))}
if(typeof module!=='undefined')module.exports={SIGNES,DIAGS,LIB,evoquer};
