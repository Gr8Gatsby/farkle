// Local presentation state; never reads or writes an installed app.
const examplePlayers = () => [{name:'Maya',score:4500},{name:'Jules',score:3900},{name:'Camille',score:3100}];
const demo = {surface:'play',players:examplePlayers(),active:0,pending:350,history:[],picks:[],target:10000,rules:{pairs:true,straight:true,triples:true,fourpair:true,opening:true},connection:'connected',width:393,large:false,captions:true};
const fmt = value => new Intl.NumberFormat('en').format(value);
const safe = value => String(value).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const paths = {
 back:'M14 5 7 12l7 7', undo:'M9 5 3 10l6 5M3 10h10a6 6 0 0 1 0 12h-2',
 plus:'M12 5v14M5 12h14', close:'m6 6 12 12M6 18 18 6', next:'m9 5 7 7-7 7',
 eye:'M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12Z',
 book:'M12 5C8 2 4 3 2 4v15c3-2 7-2 10 0 3-2 7-2 10 0V4c-3-1-7-2-10 1Zm0 0v14',
 tray:'M4 13v7h16v-7M8 8l4 4 4-4M12 3v9', share:'M12 16V3M7 8l5-5 5 5M5 12H3v9h18v-9h-2',
 star:'m12 2 3.1 6.3L22 9.4l-5 4.9 1.2 6.9L12 18l-6.2 3.2L7 14.3 2 9.4l6.9-1.1Z',
 trophy:'M7 3h10v7a5 5 0 0 1-10 0ZM7 5H3v3a5 5 0 0 0 5 5m9-8h4v3a5 5 0 0 1-5 5M12 15v6M7 21h10',
 people:'M15 21v-3a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v3m14-13a3 3 0 1 1 6 0 3 3 0 0 1-6 0M5 7a3 3 0 1 1 6 0 3 3 0 0 1-6 0m14 7a4 4 0 0 1 4 4v3',
 check:'m4 12 5 5L20 6', refresh:'M20 7v5h-5M4 17v-5h5M5 7a8 8 0 0 1 14 0M19 17a8 8 0 0 1-14 0',
 trash:'M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7M14 10v7', home:'m3 11 9-8 9 8v10h-6v-7H9v7H3Z',
 chart:'M4 21V12h4v9M10 21V7h4v14M16 21V3h4v18', settings:'M5 5h14v14H5ZM9 9h6v6H9Z', history:'M3 7h18M3 12h18M3 17h18', wifi:'M2 7a17 17 0 0 1 20 0M5 11a11 11 0 0 1 14 0M9 15a5 5 0 0 1 6 0M12 19h.01', lock:'M6 10V7a6 6 0 0 1 12 0v3M4 10h16v12H4Z', info:'M12 11v6M12 7h.01M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0'
};
const icon = name => `<svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="${paths[name]||paths.info}"/>${name==='eye'?'<circle cx="12" cy="12" r="3"/>':''}</svg>`;
const pipPositions = {1:[[50,50]],2:[[27,27],[73,73]],3:[[27,27],[50,50],[73,73]],4:[[27,27],[73,27],[27,73],[73,73]],5:[[27,27],[73,27],[50,50],[27,73],[73,73]],6:[[27,25],[73,25],[27,50],[73,50],[27,75],[73,75]]};
const dice = (faces,classes='') => `<span class="dice ${classes}" role="img" aria-label="Dice: ${faces.join(', ')}">${faces.map(face=>`<span class="die" aria-hidden="true"><svg viewBox="0 0 100 100">${pipPositions[face].map(([x,y])=>`<circle cx="${x}" cy="${y}" r="8"/>`).join('')}</svg></span>`).join('')}</span>`;
const groupDice = groups => `<span class="group-gap">${groups.map(faces=>`<span class="dice-group">${dice(faces)}<span class="group-bracket" aria-hidden="true"></span></span>`).join('')}</span>`;
const caption = text => `<span class="small muted secondary-caption">${text}</span>`;
const button = (label,action,classes='',disabled=false) => `<button type="button" class="action ${classes}" data-action="${action}" ${disabled?'disabled':''}>${label}</button>`;
const iconButton = (symbol,label,action) => `<button type="button" class="icon-btn" data-action="${action}" aria-label="${safe(label)}">${icon(symbol)}</button>`;
const avatar = (player,index) => `<span class="avatar" data-seat="${index}" aria-hidden="true">${safe(player.name.trim().slice(0,1)||'?')}</span>`;
const catalog = [
 {name:'Single 1',faces:[1],points:100,group:'Singles'}, {name:'Single 5',faces:[5],points:50,group:'Singles'},
 ...[1,2,3,4,5,6].map(face=>({name:`Three ${face}s`,faces:[face,face,face],points:face===1?300:face*100,group:'3 matching'})),
 {name:'Four matching',faces:[4,4,4,4],points:1000,group:'4 / 5 / 6 matching'},
 {name:'Five matching',faces:[5,5,5,5,5],points:2000,group:'4 / 5 / 6 matching'},
 {name:'Six matching',faces:[6,6,6,6,6,6],points:3000,group:'4 / 5 / 6 matching'},
 {name:'Straight',faces:[1,2,3,4,5,6],points:1500,group:'House rules',rule:'straight',groups:[[1,2,3,4,5,6]]},
 {name:'Three pairs',faces:[2,2,4,4,6,6],points:1500,group:'House rules',rule:'pairs',groups:[[2,2],[4,4],[6,6]]},
 {name:'Two triplets',faces:[3,3,3,5,5,5],points:2500,group:'House rules',rule:'triples',groups:[[3,3,3],[5,5,5]]},
 {name:'Four + pair',faces:[4,4,4,4,6,6],points:1500,group:'House rules',rule:'fourpair',groups:[[4,4,4,4],[6,6]]}
];
const selectedTotal = () => demo.picks.reduce((total,id)=>total+catalog[id].points,0);
const activePlayer = () => demo.players[demo.active];
const canBank = () => demo.pending>0 && (!demo.rules.opening || activePlayer().score>0 || demo.pending>=500);
const nextName = () => demo.players[(demo.active+1)%demo.players.length].name;
function standings(current,players=demo.players) {
 const shownActive=demo.surface==='finish'?0:demo.active;
 const rows=players.map((p,i)=>`<div class="player ${i===shownActive?'active':''}">${avatar(p,i)}<div class="col"><span class="player-name">${safe(p.name)}</span>${demo.surface==='finish'?'<span class="rank number">'+(i+1)+'</span>':i===shownActive&&!current?'<span class="tiny muted secondary-caption">'+icon('tray')+' banked</span>':''}</div><span class="player-score number" data-fit>${fmt(p.score)}</span></div>`).join('');
 return current?`<div class="source-card standings">${rows}</div>`:`<div class="standings">${rows}</div>`;
}
function renderTopBar(title,back='home',trailing='undo',meta='') {
 return `<div class="screen-top">${iconButton('back','Back',back)}<div class="titleblock"><div class="screen-title">${title}</div>${meta?`<div class="meta">${meta}</div>`:''}</div>${iconButton(trailing,trailing==='undo'?'Undo last turn':'Close',trailing==='undo'?'undo':'play')}</div>`;
}
const surfaceNotes = {
 play:['A quieter input surface','One compact pending score, with Clear and the guide icon alongside. Saved totals stay in the standings; Bank previews the destination.','All seven numeric shortcuts, 350, Other, Clear, Bank, Farkle, Undo, guide, player editing, and viewers.'],
 home:['Recognition before instruction','A real game and its people lead. Resume, New game, and Watch carry the navigation without explanatory sentences.','Saved game context, recent result, roster, game setup, watching, and four primary destinations.'],
 guide:['Patterns become the labels','Repeated faces share one grouping grammar. Points and selection counts align; the receipt makes additions reversible.','All 15 default entries, optional combinations, exact values, Clear, Add, Cancel, and hot-dice semantics.'],
 setup:['Rules appear as arrangements','Group boundaries distinguish pairs, triplets, and four-plus-pair. Short names remain where a drawing can be misread.','2–8 players, editable names, add/remove, all five rules, preset/custom target, and Start.'],
 learn:['One worked example carries the lesson','The same objects move from table to held group, then into saved points or a lost turn. Saved 4,500 is never discarded.','Physical dice, combinations, rerolling, bank/bust, opening minimum, full chart, target, final turns, and hot dice.'],
 watch:['Match the object on the other phone','Two phones, one room identity. Reconnecting and ended are separate states; code entry remains a route on iOS.','Nearby discovery, iOS manual code, viewer count, app-open guidance, Stop, Done, and recovery states.'],
 finish:['Celebrate, then invite','Share the win and Rematch are the two main actions. Save Image lives in the iOS share sheet; the review invitation stays quiet.','All standings, Undo, Share, image saving through Share, Rematch, close, and the requested voluntary review invitation.']
};
