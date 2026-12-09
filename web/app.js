const $=id=>document.getElementById(id);
let seq=0;
function status(msg,erro=false){$('status').textContent=msg;$('status').classList.toggle('error',erro);}
function ocultar(){ $('resultado').hidden=true;$('empty').hidden=false; }
async function get(url){const r=await fetch(url);const data=await r.json();if(!r.ok)throw new Error(data.erro||`Erro HTTP ${r.status}`);return data;}
$('form').addEventListener('submit',async e=>{
 e.preventDefault();const id=++seq;$('locais').replaceChildren();ocultar();status('Buscando cidades…');$('buscar').disabled=true;
 try{const locais=await get('/api/cidades?q='+encodeURIComponent($('cidade').value.trim()));if(id!==seq)return;if(!locais.length){status('Nenhuma cidade encontrada. Tente outro nome.');return;}
 for(const local of locais){const b=document.createElement('button');b.type='button';b.textContent=[local.nome,local.regiao,local.pais].filter(Boolean).join(' · ');b.addEventListener('click',()=>selecionar(local));$('locais').append(b);}status('Selecione o destino desejado.');}
 catch(e){if(id===seq)status(e.message,true);}finally{$('buscar').disabled=false;}
});
async function selecionar(local){const id=++seq;ocultar();status('Consultando previsão…');try{const dados=await get(`/api/previsao?lat=${encodeURIComponent(local.latitude)}&lon=${encodeURIComponent(local.longitude)}`);if(id!==seq)return;render(local,dados);$('resultado').hidden=false;$('empty').hidden=true;status('Consulta concluída.');}catch(e){if(id===seq)status(e.message,true);}}

function fmt(n){return Number(n).toLocaleString('pt-BR',{maximumFractionDigits:1});}
function dataBR(s){const [a,m,d]=String(s).split('-');return (a&&m&&d)?`${d}/${m}/${a}`:String(s);}

function render(local,dados){
 $('destino').textContent=[local.nome,local.regiao,local.pais].filter(Boolean).join(' · ');
 const a=dados.atual;
 $('temp').textContent=`${fmt(a.temperatura)} °C`;
 $('condicao').textContent=a.condicao;
 $('umidade').textContent=`${fmt(a.umidade)}%`;
 $('vento').textContent=`${fmt(a.vento)} km/h`;
 const [dia,hora='']=String(a.horario).split('T');
 $('atualizado').textContent=`Atualizado em ${dataBR(dia)} ${hora} · ${dados.fuso}`;

 const cartoes=dados.dias.map(d=>{
  const card=document.createElement('article');
  card.className='panel day';
  const linha=(tag,texto,classe)=>{const el=document.createElement(tag);el.textContent=texto;if(classe)el.className=classe;card.append(el);};
   linha('div',dataBR(d.data));
  linha('h3',d.condicao);
  linha('p',`Mín. ${fmt(d.minima)} °C · Máx. ${fmt(d.maxima)} °C`);
  linha('p',`Chuva: ${fmt(d.chuva)}%`);
  linha('p',`Vento máx.: ${fmt(d.vento)} km/h`);
  linha('p',d.recomendacao,'recomendacao');
  return card;
 });
 $('dias').replaceChildren(...cartoes);
}