demo.finalRemaining=null;
demo.finished=false;
demo.trigger=null;
function tell(message){document.getElementById('prototype-status').textContent=message;}
function snapshot(){return {players:demo.players.map(p=>({...p})),active:demo.active,pending:demo.pending,finalRemaining:demo.finalRemaining,finished:demo.finished,trigger:demo.trigger};}
function recordTurn(kind){
 if(kind==='bank'&&!canBank())return false;
 const before=snapshot(),player=activePlayer(),amount=demo.pending;
 demo.history.push({before,name:player.name,amount,kind});
 if(kind==='bank')player.score+=amount;
 if(demo.finalRemaining!==null)demo.finalRemaining--;
 else if(player.score>=demo.target){demo.finalRemaining=demo.players.length-1;demo.trigger=demo.active;}
 demo.pending=0;demo.active=(demo.active+1)%demo.players.length;
 if(demo.finalRemaining===0){demo.finished=true;demo.surface='finish';}
 return true;
}
function undoTurn(){const last=demo.history.pop();if(!last)return false;Object.assign(demo,last.before);demo.surface='play';return true;}
function setSurface(surface){demo.surface=surface;renderAll();}
function renderAll(focus){
 const positions={};document.querySelectorAll('[data-preserve-scroll]').forEach(n=>{positions[n.closest('[data-side]').dataset.side]=n.scrollTop;});
 for(const [id,current] of [['current-preview',true],['refined-preview',false]]){
  const phone=document.getElementById(id);phone.classList.toggle('narrow',demo.width===320);phone.classList.toggle('large',demo.large);
  phone.innerHTML=`<div class="statusbar" aria-hidden="true"><span>9:41</span><span>••• ▰</span></div><div class="screen">${renderScreen(current)}</div>`;
  if(!demo.captions)phone.querySelectorAll('.secondary-caption').forEach(n=>n.classList.add('hidden-caption'));
  const scroll=phone.querySelector('[data-preserve-scroll]');if(scroll)scroll.scrollTop=positions[phone.dataset.side]||0;
 }
 document.querySelectorAll('[data-surface]').forEach(b=>b.setAttribute('aria-pressed',String(b.dataset.surface===demo.surface)));
 const note=surfaceNotes[demo.surface];document.getElementById('notes').innerHTML=`<div><strong>${note[0]}</strong>${note[1]}</div><div><strong>Capabilities retained</strong>${note[2]}</div><div><strong>Critique before implementation</strong>${demo.surface==='learn'?'The worked hand uses this app’s 300-point triple ones. The saved-score frame must stay recognizable in grayscale and with animation off.':'Specialized actions keep names. Recognition of the drawings still needs observation with new players and across languages.'}</div>`;
 document.getElementById('connection-tools').hidden=demo.surface!=='watch';
 fitNumbers();if(focus)document.querySelector(focus)?.focus({preventScroll:true});
}
function fitNumbers(){
 document.querySelectorAll('[data-fit]').forEach(n=>{
  if(!n.clientWidth)return;
  n.style.fontSize='';let size=parseFloat(getComputedStyle(n).fontSize),floor=n.closest('.score-key')?14:18;
  while(n.scrollWidth>n.clientWidth+1&&size>floor){size-=.5;n.style.fontSize=size+'px';}
 });
}
function resetDemo(){Object.assign(demo,{players:examplePlayers(),active:0,pending:350,history:[],picks:[],target:10000,finalRemaining:null,finished:false,trigger:null,rules:{pairs:true,straight:true,triples:true,fourpair:true,opening:true}});renderAll();tell('Example restored: Maya 4,500 saved, 350 pending.');}
function openCustom(target=false){
 const dialog=document.getElementById('custom-dialog');dialog.dataset.mode=target?'target':'points';
 document.getElementById('custom-title').textContent=target?'Target score':'Custom amount';
 const input=document.getElementById('custom-value');input.value=target?String(demo.target):'';input.min=target?'1000':'1';input.max=target?'50000':'99999';input.step=target?'500':'1';
 dialog.showModal();input.focus();
}
document.addEventListener('click',event=>{
 const button=event.target.closest('button');if(!button||button.disabled)return;
 if(button.dataset.surface){setSurface(button.dataset.surface);return;}
 if(button.dataset.add){demo.pending+=Number(button.dataset.add);renderAll(`[data-side="${button.closest('[data-side]').dataset.side}"] [data-add="${button.dataset.add}"]`);return;}
 if(button.dataset.pick!==undefined){demo.picks.push(Number(button.dataset.pick));renderAll(`[data-side="${button.closest('[data-side]').dataset.side}"] [data-pick="${button.dataset.pick}"]`);return;}
 if(button.dataset.unpick!==undefined){demo.picks.splice(Number(button.dataset.unpick),1);renderAll();return;}
 if(button.dataset.target){demo.target=Number(button.dataset.target);renderAll();return;}
 if(button.dataset.connection){demo.connection=button.dataset.connection;document.querySelectorAll('[data-connection]').forEach(n=>n.setAttribute('aria-pressed',String(n===button)));renderAll();return;}
 const action=button.dataset.action;if(!action)return;
 if(['home','play','setup','guide','learn','watch','finish'].includes(action)){setSurface(action);return;}
 if(action.startsWith('remove-')){const index=Number(action.split('-')[1]);demo.players.splice(index,1);demo.active=Math.min(demo.active,demo.players.length-1);renderAll();return;}
 switch(action){
  case 'clear':demo.pending=0;renderAll();break;
  case 'bank':if(recordTurn('bank')){renderAll();tell('Points saved. The next player is active. Undo remains available.');}break;
  case 'farkle':document.getElementById('loss-pending').textContent=fmt(demo.pending)+' → 0';document.getElementById('loss-saved').textContent=fmt(activePlayer().score);document.getElementById('farkle-dialog').showModal();break;
  case 'confirm-farkle':recordTurn('farkle');document.getElementById('farkle-dialog').close();renderAll();tell('Only this turn’s points were discarded. Saved points are unchanged.');break;
  case 'cancel-farkle':document.getElementById('farkle-dialog').close();break;
  case 'undo':tell(undoTurn()?'Last turn restored.':'No turn to undo in this example.');renderAll();break;
  case 'undo-finish':if(!undoTurn())demo.surface='play';renderAll();break;
  case 'clear-picks':demo.picks=[];renderAll();break;
  case 'add-picks':demo.pending+=selectedTotal();demo.picks=[];setSurface('play');break;
  case 'custom':openCustom();break;
  case 'custom-target':openCustom(true);break;
  case 'cancel-custom':document.getElementById('custom-dialog').close();break;
  case 'add-player':if(demo.players.length<8){demo.players.push({name:'',score:0});renderAll();}break;
  case 'newgame':demo.surface='setup';renderAll();break;
  case 'start':demo.players=demo.players.filter(p=>p.name.trim()).map(p=>({name:p.name.trim(),score:0}));demo.pending=0;demo.active=0;demo.history=[];demo.finalRemaining=null;demo.finished=false;demo.trigger=null;setSurface('play');tell('New local example started. First bank requires 500 when enabled.');break;
  case 'rematch':demo.players=demo.players.map(p=>({...p,score:0}));demo.pending=0;demo.active=0;demo.history=[];demo.finalRemaining=null;demo.finished=false;demo.trigger=null;setSurface('play');break;
  case 'stop-watch':demo.connection='ended';renderAll();tell('Example hosting stopped.');break;
  case 'reset':resetDemo();break;
  case 'share':case 'save':tell(`${action==='share'?'Share sheet':'Save image'} remains an app action. This design document does not access Photos or share files.`);break;
  default:tell(`${action[0].toUpperCase()+action.slice(1)} remains available in the app; this study focuses on the seven selected surfaces.`);
 }
});
document.addEventListener('change',event=>{
 const n=event.target;
 if(n.dataset.rule){demo.rules[n.dataset.rule]=n.checked;demo.picks=demo.picks.filter(id=>!catalog[id].rule||demo.rules[catalog[id].rule]);renderAll();}
 if(n.dataset.player!==undefined){demo.players[Number(n.dataset.player)].name=n.value.slice(0,20);renderAll();}
 if(n.id==='preview-width'){demo.width=Number(n.value);renderAll();}
 if(n.id==='large-type'){demo.large=n.checked;renderAll();}
 if(n.id==='show-captions'){demo.captions=n.checked;renderAll();}
});
document.getElementById('custom-form').addEventListener('submit',event=>{
 event.preventDefault();const input=document.getElementById('custom-value');if(!input.reportValidity())return;
 const value=Number(input.value),target=document.getElementById('custom-dialog').dataset.mode==='target';
 if(!Number.isInteger(value)||value<(target?1000:1)||value>(target?50000:99999))return;
 if(target)demo.target=Math.floor(value/500)*500;else demo.pending+=value;
 document.getElementById('custom-dialog').close();renderAll();
});
document.addEventListener('farkle-preview-reveal',event=>{
 const tab=event.detail?.tab;
 if(typeof tab==='string'&&Object.prototype.hasOwnProperty.call(surfaceNotes,tab))setSurface(tab);
});
window.addEventListener('resize',fitNumbers);
try {
 demo.width=Number(document.getElementById('preview-width').value);
 demo.large=document.getElementById('large-type').checked;
 demo.captions=document.getElementById('show-captions').checked;
 renderAll();
 document.getElementById('preview-controls').disabled=false;
 document.getElementById('preview-loading').hidden=true;
} catch(error) {
 console.error('Interactive preview failed to initialize:',error);
 document.getElementById('preview-loading').textContent='The static comparisons are available below; interactive controls could not start.';
}
