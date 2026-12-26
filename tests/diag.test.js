const assert=require('assert'),fs=require('fs'),D=require('../app/src/main/assets/diag.js');
const F=fs.readFileSync(__dirname+'/../app/src/main/assets/fiches.js','utf8'),A=fs.readFileSync(__dirname+'/../app/src/main/assets/app.js','utf8');
const S=new Set(Object.values(D.SIGNES).flat());
for(const d of D.DIAGS){for(const x of [d.cle,...d.s].join('|').split('|'))assert(x[0]==='#'?D.LIB[x.slice(1)]:S.has(x),d.n+' : '+x);d.f.forEach(f=>assert(F.includes("F('"+f+"'"),d.n+' : '+f));const l=d.les===undefined?d.n:d.les;if(l&&d.les)assert(A.includes(l),d.n+' : '+l)}
const e=(...x)=>D.evoquer(new Set(x)).map(d=>d.n),premier=(n,...x)=>assert.equal(e(...x)[0],n,n+' <- '+e(...x));
assert.deepEqual(e(),[]);for(const s of S)assert.deepEqual(e(s),[],'un seul signe : '+s);
premier('Pneumothorax compressif','Dyspnée','Murmure aboli','Emphysème sous-cutané','#hypotension','#thorax');
premier('Anaphylaxie','Urticaire','Sibilants','#hypotension');premier('Syndrome coronarien aigu','Douleur thoracique','Sueurs','Irradiation bras ou mâchoire');
premier('AVC','Paralysie faciale','Trouble de la parole');premier('Surdosage en opioïdes','#myosis','#bradypnee','#conscience');
premier('Neurotoxique, organophosphoré','#myosis','Hypersalivation','Fasciculations','Convulsions');premier('OAP','Crépitants','Orthopnée','#desat','#hta');
premier('Asthme aigu','Sibilants','Dyspnée');premier('Hémorragie de la délivrance','Accouchement récent','Saignement vaginal','#hypotension');
premier('Traumatisme crânien grave','#coma','#conscience','#anisocorie','#energie');premier('Éclampsie ou prééclampsie','Grossesse','Convulsions','#hta');
premier('Accouchement imminent','Grossesse','Contractions','Envie de pousser');premier('Hypoglycémie','#hypoglycemie','#conscience','Sueurs');
premier('Purpura fulminans, méningite','Purpura','#fievre','#conscience');premier('Lésion médullaire','Déficit des jambes ou des 4 membres','Douleur du rachis','#energie');
premier('Hémorragie méningée','Céphalée brutale','Raideur de nuque','Vomissements');assert(e('#femme','Douleur abdominale','Malaise').includes('Grossesse extra-utérine rompue'));
premier('Choc hémorragique','Saignement actif','Pâleur','#hypotension','#indice');assert(!D.evoquer(new Set(['Sibilants','Dyspnée']),['Asthme aigu']).some(d=>d.n==='Asthme aigu'));
console.log('diagnostics : OK,',D.DIAGS.length);
