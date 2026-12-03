// Requires jsdom on the Node module path. This exercises DOM behavior, not pixel layout.
const fs=require('node:fs'),assert=require('node:assert/strict');
const {JSDOM,VirtualConsole}=require('jsdom');
const path=require('node:path').resolve(__dirname,'../docs/visual-language-v2.html');
function load(html,run=true){const errors=[];const vc=new VirtualConsole();vc.on('jsdomError',e=>errors.push(e.message));const dom=new JSDOM(html,{url:'https://example.test/visual-language-v2.html',runScripts:run?'dangerously':undefined,virtualConsole:vc,beforeParse(w){w.HTMLDialogElement.prototype.showModal=function(){this.open=true};w.HTMLDialogElement.prototype.close=function(){this.open=false};}});return {dom,errors};}
// A browser's Window.top is non-configurable; a global helper with that name fails.
const old=load('<script>function top() {} top();</script>');
assert.ok(old.errors.some(e=>/top/.test(e)),JSON.stringify(old.errors));old.dom.window.close();
const html=fs.readFileSync(path,'utf8');const {dom,errors}=load(html);const w=dom.window,d=w.document;
assert.deepEqual(errors,[]);
assert.equal(d.getElementById('preview-controls').disabled,false);
assert.equal(d.getElementById('preview-loading').hidden,true);
for(const side of ['current','refined'])assert.ok(d.querySelector('#'+side+'-preview .score-key'));
const click=s=>{const el=d.querySelector(s);assert.ok(el,s);el.click();};
const surface=s=>click(`[data-surface="${s}"]`);
click('#refined-preview [data-add="350"]');assert.equal(d.querySelector('#refined-preview .score').textContent,'700');assert.equal(d.querySelector('#current-preview .score').textContent,'700');
click('#refined-preview [data-action="bank"]');assert.equal(d.querySelector('#refined-preview .score').textContent,'0');assert.match(d.querySelector('#refined-preview .screen-title').textContent,/Jules/);
click('#refined-preview [data-action="undo"]');assert.equal(d.querySelector('#refined-preview .score').textContent,'700');
click('#refined-preview [data-action="farkle"]');assert.equal(d.getElementById('farkle-dialog').open,true);assert.equal(d.getElementById('loss-pending').textContent,'700 → 0');assert.equal(d.getElementById('loss-saved').textContent,'4,500');
click('[data-action="confirm-farkle"]');assert.equal(d.querySelector('#refined-preview .score').textContent,'0');click('#refined-preview [data-action="undo"]');
surface('guide');assert.equal(d.querySelectorAll('#refined-preview [data-pick]').length,15);
click('#refined-preview [data-pick="2"]');click('#refined-preview [data-pick="1"]');assert.match(d.querySelector('#refined-preview [data-action="add-picks"]').textContent,/350/);
click('#refined-preview [data-action="add-picks"]');assert.equal(d.querySelector('#refined-preview .score').textContent,'1,050');
click('#refined-preview [data-action="custom"]');d.getElementById('custom-value').value='125';d.getElementById('custom-form').dispatchEvent(new w.Event('submit',{bubbles:true,cancelable:true}));assert.equal(d.querySelector('#refined-preview .score').textContent,'1,175');
const width=d.getElementById('preview-width');width.value='320';width.dispatchEvent(new w.Event('change',{bubbles:true}));assert.ok(d.getElementById('refined-preview').classList.contains('narrow'));
const large=d.getElementById('large-type');large.checked=true;large.dispatchEvent(new w.Event('change',{bubbles:true}));assert.ok(d.getElementById('current-preview').classList.contains('large'));
for(const s of ['home','setup','learn','watch','finish','play']){surface(s);assert.ok(d.getElementById('refined-preview').textContent.trim().length>20,s)}
surface('watch');assert.equal(d.getElementById('connection-tools').hidden,false);click('[data-connection="reconnecting"]');assert.match(d.getElementById('refined-preview').textContent,/Reconnecting/);
assert.deepEqual(errors,[]);dom.window.close();
const staticPage=load(html,false);const sd=staticPage.dom.window.document;
assert.ok(sd.querySelector('#current-preview .score-key'));
assert.ok(sd.querySelector('#refined-preview .score-key'));
assert.equal(sd.querySelectorAll('#static-comparisons .static-case').length,7);
assert.equal(sd.querySelectorAll('#static-comparisons .phone').length,14);
assert.equal(sd.getElementById('preview-controls').disabled,true);
staticPage.dom.window.close();
console.log('Reproduced original Window.top failure. Full DOM startup and 350/Bank/Undo/Farkle/guide/custom/size/view controls pass. With JavaScript off, both initial screens and all seven comparisons remain present. Layout pixels are not measured by this test.');
