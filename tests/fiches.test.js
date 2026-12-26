const fs=require('fs'),vm=require('vm'),assert=require('assert'),d=__dirname+'/../app/src/main/assets/';
const r=vm.runInNewContext(fs.readFileSync(d+'regles.js','utf8')+fs.readFileSync(d+'fiches.js','utf8')+fs.readFileSync(d+'fiches2.js','utf8')+';({FICHES,CALCULS,SCORES})',{});
const ids=r.FICHES.map(f=>f.id),c=r.CALCULS.map(x=>x.id),s=r.SCORES.map(x=>x.id);
assert.equal(new Set(ids).size,ids.length);
for(const f of r.FICHES){assert(f.s.length>=3&&f.src,f.id);(f.l||[]).forEach(x=>assert(ids.includes(x),f.id+' -> '+x));(f.calc||[]).forEach(x=>assert(c.includes(x),f.id+' -> '+x));(f.score||[]).forEach(x=>assert(s.includes(x),f.id+' -> '+x))}
r.CALCULS.forEach(x=>x.fiche&&assert(ids.includes(x.fiche),x.id));
console.log('fiches : OK,',ids.length,'fiches,',c.length,'calculs,',s.length,'scores');
