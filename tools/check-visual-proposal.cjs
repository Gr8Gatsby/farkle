// Checks the proposal's scoring explanations and retained controls without a browser.
const fs=require('node:fs');
const vm=require('node:vm');
const assert=require('node:assert/strict');
const path=require('node:path');
const root=path.resolve(__dirname,'..');
const source=path.join(root,'docs/visual-language');
const scope={Intl,console};
Object.defineProperty(scope,'top',{get(){return scope},configurable:false});
const context=vm.createContext(scope);
const evaluate=code=>vm.runInContext(code,context);
for(const name of ['preview-core.js','preview-screens.js'])evaluate(fs.readFileSync(path.join(source,name),'utf8'));
const events=fs.readFileSync(path.join(source,'preview-events.js'),'utf8');
evaluate(events.slice(0,events.indexOf("document.addEventListener('click'")));
assert.equal(evaluate('catalog.length'),15);
assert.equal(evaluate('catalog[2].points'),300,'This app scores three ones as 300');
assert.equal(evaluate('demo.picks=[2,1];selectedTotal()'),350);
assert.equal(evaluate('canBank()'),true,'Already opened: 350 can be banked');
assert.equal(evaluate('recordTurn("bank");demo.players[0].score'),4850);
assert.equal(evaluate('demo.pending'),0);
assert.equal(evaluate('demo.active'),1);
assert.equal(evaluate('undoTurn();demo.players[0].score'),4500);
assert.equal(evaluate('demo.pending'),350);
assert.equal(evaluate('recordTurn("farkle");demo.players[0].score'),4500,'Farkle never removes saved points');
assert.equal(evaluate('demo.pending'),0);
evaluate('undoTurn();demo.players[0].score=0;demo.pending=350');
assert.equal(evaluate('canBank()'),false);
assert.equal(evaluate('recordTurn("bank")'),false);
assert.equal(evaluate('demo.players[0].score'),0);
evaluate('demo.pending=500');assert.equal(evaluate('recordTurn("bank")'),true);
// Exercise a complete final round and an equal-score tie won by its starter.
evaluate('demo.players=[{name:"A",score:0},{name:"B",score:0},{name:"C",score:0}];demo.active=1;demo.pending=1000;demo.target=1000;demo.finalRemaining=null;demo.history=[];demo.finished=false;');
evaluate('recordTurn("bank")');assert.equal(evaluate('demo.finalRemaining'),2);assert.equal(evaluate('demo.trigger'),1);
evaluate('demo.pending=500;recordTurn("bank")');assert.equal(evaluate('demo.finalRemaining'),1);
evaluate('demo.pending=1000;recordTurn("bank")');assert.equal(evaluate('demo.finished'),true);
assert.match(evaluate('renderFinish(false)'),/<em>B<\/em> wins\./,'A tie must favor the final-round starter');
assert.equal(evaluate('undoTurn();demo.finalRemaining'),1);
// All seven states render in both directions. No native app functionality is executed.
evaluate('demo.players=examplePlayers();demo.active=0;demo.pending=350;demo.finalRemaining=null;demo.finished=false;demo.target=10000;demo.picks=[];');
for(const surface of ['play','home','guide','setup','learn','watch','finish']){
 evaluate(`demo.surface=${JSON.stringify(surface)}`);
 for(const current of [true,false])assert.ok(evaluate(`renderScreen(${current})`).length>500,surface);
}
evaluate('demo.surface="play"');
for(const current of [true,false]){
 const markup=evaluate(`renderPad(${current})`);
 for(const score of [50,100,300,350,500,1000,1500])assert.ok(markup.includes(`data-add="${score}"`));
 for(const action of ['custom','clear','bank','farkle','guide'])assert.ok(markup.includes(`data-action="${action}"`));
}
evaluate('demo.rules.pairs=false');assert.ok(!evaluate('renderGuide(false)').includes('Add Three pairs'));
assert.match(evaluate('reviewInvitation()'),/id6770128907\?action=write-review/);
assert.match(evaluate('reviewInvitation()'),/Enjoy the game\?/);
assert.match(evaluate('reviewInvitation()'),/Leave a 5-star review/);
console.log('Passed: 15 combos, 350, saved/pending separation, opening guard, Bank/Farkle/Undo, final-round tie, seven paired surfaces, all pad actions, rule filtering, and voluntary review URL.');
console.log('These are offline logic/content checks; they do not verify browser layout or assistive-technology behavior.');
