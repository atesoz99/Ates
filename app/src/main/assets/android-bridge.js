(() => {
  'use strict';
  if (location.origin !== 'https://appassets.androidplatform.net' || top !== window || !window.AndroidVocab) return;
  window.webkit = {messageHandlers:{vocab:{postMessage:message=>AndroidVocab.postMessage(JSON.stringify(message))}}};
  const painted=()=>requestAnimationFrame(()=>requestAnimationFrame(()=>webkit.messageHandlers.vocab.postMessage({action:'painted'})));
  if(document.readyState==='loading')addEventListener('DOMContentLoaded',painted,{once:true});else painted();
  window.VocabAndroidBack = () => {
    const prompt=document.getElementById('data-confirm');
    if(prompt&&!prompt.hidden){prompt.querySelector('[data-action="data-prompt-cancel"]')?.click();return true;}
    for(const menu of document.querySelectorAll('details.item-menu[open]')){menu.open=false;return true;}
    const overlay=document.getElementById('overlay');
    if(overlay&&!overlay.hidden){document.getElementById('dialog-close')?.click();return true;}
    const back=document.querySelector('[data-action="sets-back"],[data-action="notes-root"]');
    if(back){back.click();return true;}
    const home=document.querySelector('[data-nav="home"]');
    if(home&&!home.classList.contains('active')){home.click();return true;}
    return false;
  };
})();
