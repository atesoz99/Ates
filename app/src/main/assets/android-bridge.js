(() => {
  'use strict';
  if (location.origin !== 'https://appassets.androidplatform.net' || window.top !== window) return;
  window.HesapNativeDatePicker = true;
  window.webkit = {messageHandlers: {hesap: {postMessage: message => AndroidHesap.postMessage(JSON.stringify(message))}}};
  // Distinguish touch/pointer activation from keyboard navigation on circular header buttons.
  document.addEventListener('pointerdown', () => document.documentElement.classList.add('android-pointer-input'), true);
  document.addEventListener('keydown', event => {
    if (!event.ctrlKey && !event.metaKey && !event.altKey) document.documentElement.classList.remove('android-pointer-input');
  }, true);
  // Theme messages and Android back handling do not change financial calculations or HTML layout.
  const sendTheme = () => window.webkit.messageHandlers.hesap.postMessage({action:'theme',dark:document.documentElement.dataset.theme==='dark',theme:document.documentElement.dataset.theme});
  new MutationObserver(sendTheme).observe(document.documentElement,{attributes:true,attributeFilter:['data-theme']});
  window.HesapAndroidBack = () => {
    const date=document.getElementById('payment-date-overlay');
    if(date && !date.hidden){document.getElementById('payment-date-cancel').click();return true;}
    for(const [overlay,close] of [['restore-review','restore-cancel'],['legal-document','legal-close'],['performance-info-overlay','performance-info-close'],['charts-info-overlay','charts-info-close'],['yearly-payment-info-overlay','yearly-payment-info-close'],['monthly-payment-info-overlay','monthly-payment-info-close'],['gold-conversion-info-overlay','gold-conversion-info-close'],['comparison-overlay','comparison-close'],['performance-overlay','performance-close'],['data-delete-confirm','data-delete-cancel'],['data-restore-confirm','data-restore-cancel'],['term-delete-confirm','term-delete-cancel'],['asset-info-overlay','asset-info-close'],['track-info-overlay','track-info-close'],['term-info-overlay','term-info-close'],['term-entry-overlay','term-entry-close'],['payment-entry-overlay','payment-entry-close'],['calendar-overlay','calendar-close'],['notifications-overlay','notifications-close'],['account-overlay','account-close']]){
      const el=document.getElementById(overlay),button=document.getElementById(close);
      if(el && !el.hidden && button && !button.disabled){button.click();return true;}
    }
    if(document.activeElement && ['INPUT','TEXTAREA','SELECT'].includes(document.activeElement.tagName)){document.activeElement.blur();return true;}
    const home=document.querySelector('[data-tab="home"]');
    if(home && !document.getElementById('home').classList.contains('active')){home.click();return true;}
    return false;
  };
  addEventListener('DOMContentLoaded',()=>{
    const pages=Array.from(document.querySelectorAll('.account-overlay'));
    const syncPages=()=>document.body.classList.toggle('android-page-open',pages.some(page=>!page.hidden));
    const observer=new MutationObserver(syncPages);
    for(const page of pages)observer.observe(page,{attributes:true,attributeFilter:['hidden']});
    syncPages();
  },{once:true});
  addEventListener('DOMContentLoaded',()=>requestAnimationFrame(()=>requestAnimationFrame(()=>{sendTheme();window.webkit.messageHandlers.hesap.postMessage({action:'ready'});})),{once:true});
})();
// Keep the home-screen target widget on the active currency ledger.
(() => {
  if (location.origin !== 'https://appassets.androidplatform.net' || top !== window || !window.AndroidHesap) return;
  const key='finansim-prototype-v1',original=Storage.prototype.setItem;
  let signature='';
  function snapshot(value){try{const data=JSON.parse(value||'{}'),payload={action:'widgetSnapshot',dailyGoal:Math.max(0,Number(data.dailyGoal)||0),language:data.language==='en'?'en':'tr',currency:({TRY:'TRY',Dolar:'USD',Euro:'EUR',Pound:'GBP'})[data.mainCurrency]||'TRY'},next=JSON.stringify(payload);if(next!==signature){signature=next;AndroidHesap.postMessage(next)}}catch{}}
  Storage.prototype.setItem=function(name,value){original.call(this,name,value);if(this===localStorage&&name===key)snapshot(value)};
  addEventListener('DOMContentLoaded',()=>snapshot(localStorage.getItem(key)),{once:true});
})();
