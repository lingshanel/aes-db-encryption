(function(){
  'use strict';

  const PAGE_SIZE=7;
  const seed={
    facility_inspection:{
      label:'시설 안전점검',description:'공공시설 정기 안전점검 결과 표본',columns:[
        {key:'facility_code',label:'시설 코드',type:'text'},{key:'facility_name',label:'시설명',type:'text'},
        {key:'inspection_grade',label:'점검 등급',type:'text'},{key:'inspection_team',label:'점검 부서',type:'text'},
        {key:'location_point',label:'위치 좌표',type:'geometry'},{key:'inspected_at',label:'점검일',type:'date'}],
      rows:[
        {gid:1,facility_code:'PF-1001',facility_name:'가온 생활문화센터',inspection_grade:'양호',inspection_team:'시설안전 1팀',location_point:'POINT(126.978 37.566)',inspected_at:'2026-10-04'},
        {gid:2,facility_code:'PF-1002',facility_name:'누리 시민체육관',inspection_grade:'보통',inspection_team:'시설안전 2팀',location_point:'POINT(126.982 37.563)',inspected_at:'2026-10-07'},
        {gid:3,facility_code:'PF-1003',facility_name:'다온 복합지원센터',inspection_grade:'양호',inspection_team:'시설안전 1팀',location_point:'POINT(126.975 37.561)',inspected_at:'2026-10-09'},
        {gid:4,facility_code:'PF-1004',facility_name:'라온 청소년센터',inspection_grade:'점검필요',inspection_team:'기동안전반',location_point:'POINT(126.990 37.568)',inspected_at:'2026-10-12'},
        {gid:5,facility_code:'PF-1005',facility_name:'마루 공공도서관',inspection_grade:'양호',inspection_team:'시설안전 3팀',location_point:'POINT(126.971 37.570)',inspected_at:'2026-10-15'},
        {gid:6,facility_code:'PF-1006',facility_name:'바른 주민지원관',inspection_grade:'보통',inspection_team:'시설안전 2팀',location_point:'POINT(126.986 37.559)',inspected_at:'2026-10-18'},
        {gid:7,facility_code:'PF-1007',facility_name:'새롬 열린광장',inspection_grade:'양호',inspection_team:'시설안전 1팀',location_point:'POINT(126.968 37.564)',inspected_at:'2026-10-21'},
        {gid:8,facility_code:'PF-1008',facility_name:'아람 복지회관',inspection_grade:'점검필요',inspection_team:'기동안전반',location_point:'POINT(126.994 37.572)',inspected_at:'2026-10-23'},
        {gid:9,facility_code:'PF-1009',facility_name:'온빛 공영주차장',inspection_grade:'보통',inspection_team:'시설안전 3팀',location_point:'POINT(126.973 37.557)',inspected_at:'2026-10-27'}]
    },
    shelter_capacity:{
      label:'생활안전 대피시설',description:'권역별 대피시설 수용정보 표본',columns:[
        {key:'shelter_name',label:'시설명',type:'text'},{key:'district',label:'관리 권역',type:'text'},
        {key:'capacity',label:'수용 인원',type:'integer'},{key:'accessibility',label:'접근성',type:'text'},
        {key:'manager_contact',label:'관리 연락처',type:'text'},{key:'updated_at',label:'갱신일',type:'date'}],
      rows:[
        {gid:1,shelter_name:'중앙권역 1호',district:'중앙권역',capacity:320,accessibility:'무장애',manager_contact:'02-000-1001',updated_at:'2026-11-01'},
        {gid:2,shelter_name:'서부권역 1호',district:'서부권역',capacity:180,accessibility:'일반',manager_contact:'02-000-1002',updated_at:'2026-11-01'},
        {gid:3,shelter_name:'동부권역 1호',district:'동부권역',capacity:250,accessibility:'무장애',manager_contact:'02-000-1003',updated_at:'2026-11-03'},
        {gid:4,shelter_name:'남부권역 1호',district:'남부권역',capacity:410,accessibility:'무장애',manager_contact:'02-000-1004',updated_at:'2026-11-05'},
        {gid:5,shelter_name:'북부권역 1호',district:'북부권역',capacity:205,accessibility:'일반',manager_contact:'02-000-1005',updated_at:'2026-11-06'},
        {gid:6,shelter_name:'중앙권역 2호',district:'중앙권역',capacity:140,accessibility:'일반',manager_contact:'02-000-1006',updated_at:'2026-11-08'}]
    },
    energy_usage:{
      label:'공공청사 에너지',description:'월별 공공청사 에너지 사용량 표본',columns:[
        {key:'facility_name',label:'시설명',type:'text'},{key:'usage_month',label:'사용 월',type:'text'},
        {key:'electricity_kwh',label:'전력 사용량',type:'integer'},{key:'gas_m3',label:'가스 사용량',type:'integer'},
        {key:'emissions_grade',label:'배출 등급',type:'text'}],
      rows:[
        {gid:1,facility_name:'가온 행정관',usage_month:'2026-08',electricity_kwh:18420,gas_m3:920,emissions_grade:'B'},
        {gid:2,facility_name:'가온 행정관',usage_month:'2026-09',electricity_kwh:17210,gas_m3:870,emissions_grade:'A'},
        {gid:3,facility_name:'누리 지원관',usage_month:'2026-08',electricity_kwh:13500,gas_m3:710,emissions_grade:'B'},
        {gid:4,facility_name:'누리 지원관',usage_month:'2026-09',electricity_kwh:12980,gas_m3:690,emissions_grade:'A'},
        {gid:5,facility_name:'다온 민원관',usage_month:'2026-08',electricity_kwh:22110,gas_m3:1050,emissions_grade:'C'},
        {gid:6,facility_name:'다온 민원관',usage_month:'2026-09',electricity_kwh:20940,gas_m3:990,emissions_grade:'B'}]
    }
  };

  let datasets=clone(seed),activeKey='facility_inspection',page=1,selectedRow=null,selectedCells=new Set(),cryptoKey=null,lastFocus=null;
  const $=id=>document.getElementById(id);
  const els={datasetList:$('dataset-list'),metricDataset:$('metric-dataset'),metricTable:$('metric-table'),metricRows:$('metric-rows'),metricEncrypted:$('metric-encrypted'),metricSelected:$('metric-selected'),metricRowSelected:$('metric-row-selected'),tableTitle:$('table-title'),tableDescription:$('table-description'),tableHead:$('table-head'),tableBody:$('table-body'),totalCount:$('total-count'),pagination:$('pagination'),selectedRowCount:$('selected-row-count'),selectedCellCount:$('selected-cell-count'),editBtn:$('edit-btn'),deleteBtn:$('delete-btn'),encryptBtn:$('encrypt-btn'),decryptBtn:$('decrypt-btn'),modal:$('modal'),modalTitle:$('modal-title'),modalKicker:$('modal-kicker'),modalDescription:$('modal-description'),modalContent:$('modal-content'),modalActions:$('modal-actions'),toast:$('toast-region')};
  function clone(value){return JSON.parse(JSON.stringify(value));}
  function active(){return datasets[activeKey];}
  function isEncrypted(value){return typeof value==='string'&&value.startsWith('ENC:');}
  function cellId(gid,key){return `${gid}::${key}`;}
  function parseCellId(id){const i=id.indexOf('::');return{gid:Number(id.slice(0,i)),key:id.slice(i+2)};}
  function escapeHtml(value){return String(value??'').replace(/[&<>'"]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;',"'":'&#39;','"':'&quot;'}[c]));}
  function currentRows(){const start=(page-1)*PAGE_SIZE;return active().rows.slice(start,start+PAGE_SIZE);}
  function selectedRowData(){return active().rows.find(r=>r.gid===selectedRow)||null;}
  function countEncrypted(){return active().rows.reduce((sum,row)=>sum+active().columns.filter(c=>isEncrypted(row[c.key])).length,0);}

  function renderDatasets(){els.datasetList.innerHTML=Object.entries(datasets).map(([key,d])=>`<button type="button" class="dataset-item ${key===activeKey?'active':''}" data-dataset="${key}" role="listitem"><strong>${escapeHtml(d.label)}</strong><span>${escapeHtml(d.description)}</span><small>${key}</small></button>`).join('');}
  function renderHeader(){const d=active();els.metricDataset.textContent=d.label;els.metricTable.textContent=activeKey;els.metricRows.textContent=d.rows.length;els.metricEncrypted.textContent=countEncrypted();els.metricSelected.textContent=selectedCells.size;els.metricRowSelected.textContent=selectedRow?`gid ${selectedRow} 행 선택`:'선택 행 없음';els.tableTitle.textContent=d.label;els.tableDescription.textContent=d.description;els.totalCount.textContent=d.rows.length;els.selectedRowCount.textContent=selectedRow?1:0;els.selectedCellCount.textContent=selectedCells.size;els.editBtn.disabled=!selectedRow;els.deleteBtn.disabled=!selectedRow;const selectedValues=[...selectedCells].map(parseCellId).map(x=>active().rows.find(r=>r.gid===x.gid)?.[x.key]);els.encryptBtn.disabled=!selectedValues.some(v=>v!==null&&v!==''&&!isEncrypted(v));els.decryptBtn.disabled=!selectedValues.some(isEncrypted);}
  function renderTable(){const d=active();els.tableHead.innerHTML=`<tr><th class="select-col">행</th><th class="no-col">NO</th><th class="gid-col">gid [PK]</th>${d.columns.map(c=>`<th>${escapeHtml(c.label)} <small>(${c.type})</small></th>`).join('')}<th class="type-col">자료형</th><th class="status-col">암호화 상태</th></tr>`;const start=(page-1)*PAGE_SIZE;els.tableBody.innerHTML=currentRows().map((row,index)=>{const encryptedCount=d.columns.filter(c=>isEncrypted(row[c.key])).length;return `<tr class="${selectedRow===row.gid?'row-selected':''}"><td class="select-col"><input class="row-radio" type="radio" name="selected-row" value="${row.gid}" aria-label="gid ${row.gid} 행 선택" ${selectedRow===row.gid?'checked':''}></td><td class="no-col">${start+index+1}</td><td>${row.gid}</td>${d.columns.map(c=>{const value=row[c.key],id=cellId(row.gid,c.key),encrypted=isEncrypted(value);return `<td><label class="cell-wrap"><input class="cell-checkbox" type="checkbox" data-cell="${id}" ${selectedCells.has(id)?'checked':''} ${value===null||value===''?'disabled':''}><span class="cell-value ${encrypted?'encrypted':''} ${value===null||value===''?'null-value':''}" title="${escapeHtml(value??'NULL')}">${escapeHtml(value===null||value===''?'NULL':value)}</span></label></td>`;}).join('')}<td>${escapeHtml(d.columns[0]?.type||'text')} 외</td><td><span class="status-pill ${encryptedCount?'encrypted':''}">${encryptedCount?`암호문 ${encryptedCount}셀`:'평문'}</span></td></tr>`;}).join('');renderPagination();renderHeader();}
  function renderPagination(){const total=Math.max(1,Math.ceil(active().rows.length/PAGE_SIZE));page=Math.min(page,total);let html=`<button class="page-button" data-page="${page-1}" ${page===1?'disabled':''}>이전</button>`;for(let i=1;i<=total;i++)html+=`<button class="page-button ${i===page?'active':''}" data-page="${i}" ${i===page?'aria-current="page"':''}>${i}</button>`;html+=`<button class="page-button" data-page="${page+1}" ${page===total?'disabled':''}>다음</button>`;els.pagination.innerHTML=html;}
  function render(){renderDatasets();renderTable();}
  function clearSelection(){selectedRow=null;selectedCells.clear();renderTable();}

  function openModal({kicker='DATA ACTION',title,description='',content='',actions=[]}){lastFocus=document.activeElement;els.modalKicker.textContent=kicker;els.modalTitle.textContent=title;els.modalDescription.textContent=description;els.modalContent.innerHTML=content;els.modalActions.innerHTML=actions.map(a=>`<button type="button" class="button ${a.kind||'secondary'}" data-modal-action="${a.id}">${a.label}</button>`).join('');els.modal.hidden=false;document.body.style.overflow='hidden';setTimeout(()=>els.modal.querySelector('input,select,button')?.focus(),0);}
  function closeModal(){els.modal.hidden=true;document.body.style.overflow='';lastFocus?.focus();}
  function toast(message,error=false){const node=document.createElement('div');node.className=`toast${error?' error':''}`;node.textContent=message;els.toast.appendChild(node);setTimeout(()=>node.remove(),3200);}
  function formContent(row){return `<form id="row-form" class="form-grid">${active().columns.map(c=>`<div class="form-field"><label for="field-${c.key}">${escapeHtml(c.label)}</label><input id="field-${c.key}" name="${c.key}" type="${c.type==='date'?'date':c.type==='integer'?'number':'text'}" value="${escapeHtml(row?.[c.key]??'')}" ${isEncrypted(row?.[c.key])?'disabled':''}><small>${c.type}${isEncrypted(row?.[c.key])?' · 암호화된 셀은 복호화 후 수정':''}</small></div>`).join('')}</form>`;}
  function openCreate(){openModal({kicker:'CREATE ROW',title:'안전점검 데이터 생성',description:'가상 데이터셋에 새 행을 추가합니다.',content:formContent(null),actions:[{id:'cancel',label:'취소'},{id:'save-create',label:'저장',kind:'primary'}]});}
  function openEdit(){const row=selectedRowData();if(!row)return;openModal({kicker:'UPDATE ROW',title:'안전점검 데이터 수정',description:`gid ${row.gid} 행의 값을 수정합니다.`,content:formContent(row),actions:[{id:'cancel',label:'취소'},{id:'save-edit',label:'저장',kind:'primary'}]});}
  function readForm(){const form=$('row-form'),result={};active().columns.forEach(c=>{const input=form.elements[c.key];if(!input||input.disabled)return;result[c.key]=c.type==='integer'?(input.value===''?null:Number(input.value)):input.value;});return result;}
  function saveCreate(){const rows=active().rows,gid=rows.length?Math.max(...rows.map(r=>r.gid))+1:1;rows.push({gid,...readForm()});closeModal();page=Math.ceil(rows.length/PAGE_SIZE);render();toast(`gid ${gid} 행을 생성했습니다.`);}
  function saveEdit(){const row=selectedRowData();if(!row)return;Object.assign(row,readForm());closeModal();render();toast(`gid ${row.gid} 행을 수정했습니다.`);}
  function openDelete(){const row=selectedRowData();if(!row)return;openModal({kicker:'DELETE ROW',title:'행 삭제',description:`gid ${row.gid} 행을 삭제합니다.`,content:`<p class="danger-message">삭제한 데이터는 복구할 수 없습니다. 포트폴리오 데모에서는 초기화 버튼으로 전체 표본을 복원할 수 있습니다.</p>`,actions:[{id:'cancel',label:'취소'},{id:'confirm-delete',label:'삭제',kind:'danger-outline'}]});}
  function confirmDelete(){const gid=selectedRow;active().rows=active().rows.filter(r=>r.gid!==gid);closeModal();clearSelection();toast(`gid ${gid} 행을 삭제했습니다.`);}
  function selectedTargets(){return [...selectedCells].map(parseCellId).filter(t=>active().rows.some(r=>r.gid===t.gid));}
  function openCrypto(operation){const targets=selectedTargets().filter(t=>{const v=active().rows.find(r=>r.gid===t.gid)[t.key];return operation==='encrypt'?!isEncrypted(v):isEncrypted(v);});if(!targets.length){toast(operation==='encrypt'?'암호화할 평문 셀을 선택하세요.':'복호화할 암호문 셀을 선택하세요.',true);return;}const label=operation==='encrypt'?'암호화':'복호화';openModal({kicker:`${operation.toUpperCase()} CELLS`,title:`선택 데이터 ${label}`,description:`처리할 ${targets.length}개 셀을 확인해 주세요.`,content:`<div class="confirm-summary"><div><span>데이터셋</span><strong>${escapeHtml(active().label)}</strong></div><div><span>처리 방식</span><strong>AES-256-GCM ${label}</strong></div><div><span>선택 건수</span><strong>${targets.length}셀</strong></div></div><ul class="confirm-list">${targets.slice(0,8).map(t=>`<li><strong>gid ${t.gid}</strong><span>${escapeHtml(active().columns.find(c=>c.key===t.key)?.label||t.key)}</span><span>${escapeHtml(String(active().rows.find(r=>r.gid===t.gid)[t.key]).slice(0,44))}</span></li>`).join('')}</ul>${targets.length>8?`<p>외 ${targets.length-8}개 셀</p>`:''}`,actions:[{id:'cancel',label:'취소'},{id:`confirm-${operation}`,label:`${label} 실행`,kind:operation==='encrypt'?'dark':'primary'}]});}
  async function getKey(){if(!cryptoKey)cryptoKey=await crypto.subtle.generateKey({name:'AES-GCM',length:256},true,['encrypt','decrypt']);return cryptoKey;}
  function bytesToBase64(bytes){let binary='';bytes.forEach(b=>binary+=String.fromCharCode(b));return btoa(binary);}
  function base64ToBytes(value){const binary=atob(value),bytes=new Uint8Array(binary.length);for(let i=0;i<binary.length;i++)bytes[i]=binary.charCodeAt(i);return bytes;}
  async function encryptValue(value,type){const key=await getKey(),iv=crypto.getRandomValues(new Uint8Array(12)),plain=new TextEncoder().encode(JSON.stringify({type,value})),cipher=new Uint8Array(await crypto.subtle.encrypt({name:'AES-GCM',iv},key,plain)),packed=new Uint8Array(iv.length+cipher.length);packed.set(iv);packed.set(cipher,iv.length);return `ENC:${bytesToBase64(packed)}`;}
  async function decryptValue(value){const key=await getKey(),packed=base64ToBytes(value.slice(4)),iv=packed.slice(0,12),cipher=packed.slice(12),plain=await crypto.subtle.decrypt({name:'AES-GCM',iv},key,cipher),parsed=JSON.parse(new TextDecoder().decode(plain));return parsed.value;}
  async function executeCrypto(operation){const targets=selectedTargets();try{for(const t of targets){const row=active().rows.find(r=>r.gid===t.gid),column=active().columns.find(c=>c.key===t.key),value=row[t.key];if(operation==='encrypt'&&!isEncrypted(value)&&value!==null&&value!=='')row[t.key]=await encryptValue(value,column.type);if(operation==='decrypt'&&isEncrypted(value))row[t.key]=await decryptValue(value);}closeModal();selectedCells.clear();render();toast(`${targets.length}개 셀 ${operation==='encrypt'?'암호화':'복호화'}를 완료했습니다.`);}catch(error){closeModal();toast('현재 세션에서 처리할 수 없는 암호문입니다. 데모를 초기화해 주세요.',true);}}
  function resetDemo(){datasets=clone(seed);activeKey='facility_inspection';page=1;selectedRow=null;selectedCells.clear();cryptoKey=null;render();toast('가상 데이터를 초기 상태로 복원했습니다.');}

  document.addEventListener('click',e=>{const dataset=e.target.closest('[data-dataset]');if(dataset){activeKey=dataset.dataset.dataset;page=1;selectedRow=null;selectedCells.clear();render();return;}const pageBtn=e.target.closest('[data-page]');if(pageBtn&&!pageBtn.disabled){page=Number(pageBtn.dataset.page);renderTable();return;}if(e.target.matches('[data-close-modal]'))closeModal();const action=e.target.closest('[data-modal-action]')?.dataset.modalAction;if(action==='cancel')closeModal();if(action==='save-create')saveCreate();if(action==='save-edit')saveEdit();if(action==='confirm-delete')confirmDelete();if(action==='confirm-encrypt')executeCrypto('encrypt');if(action==='confirm-decrypt')executeCrypto('decrypt');});
  document.addEventListener('change',e=>{if(e.target.matches('.row-radio')){selectedRow=Number(e.target.value);renderTable();}if(e.target.matches('.cell-checkbox')){e.target.checked?selectedCells.add(e.target.dataset.cell):selectedCells.delete(e.target.dataset.cell);renderHeader();}});
  document.addEventListener('keydown',e=>{if(e.key==='Escape'&&!els.modal.hidden)closeModal();});
  $('create-btn').addEventListener('click',openCreate);els.editBtn.addEventListener('click',openEdit);els.deleteBtn.addEventListener('click',openDelete);els.encryptBtn.addEventListener('click',()=>openCrypto('encrypt'));els.decryptBtn.addEventListener('click',()=>openCrypto('decrypt'));$('clear-selection').addEventListener('click',clearSelection);$('reset-demo').addEventListener('click',()=>openModal({kicker:'RESET DEMO',title:'데모 데이터 초기화',description:'현재 변경한 내용을 모두 지우고 가상 표본을 복원합니다.',content:'<p class="danger-message">생성·수정·삭제·암복호화 결과가 모두 초기 상태로 돌아갑니다.</p>',actions:[{id:'cancel',label:'취소'},{id:'reset',label:'초기화',kind:'danger-outline'}]}));
  els.modalActions.addEventListener('click',e=>{if(e.target.dataset.modalAction==='reset'){closeModal();resetDemo();}});
  render();
})();
