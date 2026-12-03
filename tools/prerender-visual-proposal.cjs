// Produce readable HTML before any browser script runs.
const fs=require('node:fs');
const path=require('node:path');
const vm=require('node:vm');
const source=path.resolve(__dirname,'../docs/visual-language');
const scope={Intl};
// Catch collisions with the browser's non-configurable Window.top global.
Object.defineProperty(scope,'top',{get(){return scope},configurable:false});
const context=vm.createContext(scope);
for(const name of ['preview-core.js','preview-screens.js']){
 vm.runInContext(fs.readFileSync(path.join(source,name),'utf8'),context);
}
vm.runInContext('demo.finalRemaining=null;demo.finished=false;demo.trigger=null;',context);
const evaluate=code=>vm.runInContext(code,context);
const screen=current=>`<div class="statusbar" aria-hidden="true"><span>9:41</span><span>••• ▰</span></div><div class="screen">${evaluate(`renderScreen(${current})`)}</div>`;
function staticControls(markup){
 return markup.replace(/\sdata-(?:action|add|pick|unpick|target|rule|player|preserve-scroll|fit)(?:="[^"]*")?/g,'')
  .replace(/<(button|input)\b([^>]*)>/g,(_,tag,attrs)=>`<${tag}${attrs}${/\bdisabled\b/.test(attrs)?'':' disabled'}>`);
}
const initialCurrent=staticControls(screen(true));
const initialRefined=staticControls(screen(false));
const titles={play:'At the table',home:'Home',guide:'Guide',setup:'Setup',learn:'Learn',watch:'Viewers',finish:'Finish'};
const comparisons=[];
for(const [surface,title] of Object.entries(titles)){
 evaluate(`demo.surface=${JSON.stringify(surface)}`);
 comparisons.push(`<section class="static-case"><h3>${title}</h3><div class="pair"><div class="preview-column"><div class="preview-label"><strong>Current composition</strong><span>Static reconstruction</span></div><div class="phone">${staticControls(screen(true))}</div></div><div class="preview-column"><div class="preview-label"><strong>Refined direction</strong><span>Static proposal</span></div><div class="phone">${staticControls(screen(false))}</div></div></div></section>`);
}
evaluate('demo.surface="play"');
const notes=evaluate('surfaceNotes.play');
const initialNotes=`<div><strong>${notes[0]}</strong>${notes[1]}</div><div><strong>Capabilities retained</strong>${notes[2]}</div><div><strong>Design critique</strong>Specialized actions keep names; recognition across languages remains to be tested.</div>`;
process.stdout.write(JSON.stringify({initialCurrent,initialRefined,initialNotes,staticComparisons:comparisons.join('\n')}));
