'use strict'
const el = id => document.getElementById(id)
const show = (id, visible) => { el(id).hidden = !visible }
const text = (id, value) => { el(id).textContent = value }
let state = null, busy = false, online = false, last = 0, pending = false
let timer, messageTimer, confirmAction
let page = 'home', form = null, changes = {}, stale = false
const pad = n => String(n).padStart(2, '0')
function duration(ms) {
  const s = Math.max(0, Math.ceil(ms / 1000))
  return [Math.floor(s / 3600), Math.floor(s / 60) % 60, s % 60].map(pad).join(':')
}
function say(value) {
  clearTimeout(messageTimer)
  text('message', value)
  show('message', !!value)
  messageTimer = setTimeout(() => show('message', false), 4400)
}
function lockControls() {
  for (const button of document.querySelectorAll('[data-action]')) {
    const action = button.dataset.action
    button.disabled = !state || busy || !online ||
      (state.free && ['15','30','60','free'].includes(action))
  }
  el('entry').querySelector('button').disabled = busy || !online
  for (const tab of el('tabs').children) tab.disabled = busy || !online
  el('reload').disabled = busy || !online
  el('save').disabled = busy || !online || stale || !Object.keys(changes).length
  for (const btn of el('channelPage').querySelectorAll('button')) btn.disabled = busy || !online
  if (page === 'channels') checkName()
}
function renderClock() {
  if (!state || !online) return
  const total = (state.limit + state.bonus) * 60000
  const used = state.used + (state.watching ? performance.now() - last : 0)
  text('remaining', state.free ? 'Không giới hạn' : duration(total - used))
  el('remaining').classList.toggle('unlimited', state.free)
  text('used', duration(used))
  show('bar', !state.free)
  el('bar').value = total ? Math.max(0, 100 - used / total * 100) : 100
}
function render(s) {
  last = performance.now()
  state = s
  show('welcome', false)
  show('tabs', true)
  show('panel', page === 'home')
  text('target', s.name)
  text('channelTV', s.name)
  if (form && !stale && form.date !== s.date) markStale()
  text('name', s.name)
  text('today', (s.holiday ? 'Ngày lễ' : 'Hôm nay') + '  ·  ' + s.date.split('-').reverse().join('/'))
  text('activity', s.youtube ? 'Đang mở YouTube' : s.watching ? 'Đang dùng ứng dụng có giới hạn' : 'Đang dừng tính giờ')
  text('limit', s.limit ? s.limit + ' phút' : 'Tự do')
  text('extra', s.bonus + ' phút')
  const reason = {MANUAL_LOCK:'Giờ xem đang tạm dừng', DAILY_LIMIT:'Đã hết giờ xem',
    BLOCKED_WINDOW:'Đang trong khung giờ cấm', SESSION_BREAK:'Đang nghỉ mắt'}[s.reason]
  show('rule', !!reason)
  text('rule', reason || '')
  text('lock', s.manual ? 'Bỏ tạm khóa' : 'Tạm khóa ngay')
  el('lock').dataset.action = s.manual ? 'unlock' : 'lock'
  renderClock()
}
function connection(ok) {
  online = ok
  el('network').className = ok ? 'on' : 'off'
  text('network', ok ? 'Đã kết nối' : 'Mất kết nối')
  text('retry', 'Kết nối lại')
  show('retry', !ok)
  if (!ok) {
    if (el('ask').open) el('ask').close()
    say('Kiểm tra Wi-Fi, địa chỉ TV và chức năng liên kết.')
  }
}
function welcome(wait) {
  state = null
  switchPage('home')
  show('tabs', false)
  if (el('ask').open) el('ask').close()
  show('welcome', true)
  show('panel', false)
  show('pair', !wait)
  show('waiting', wait)
  pending = wait
}
async function request(path, body = {}) {
  if (busy) return
  const settings = path === 'time' || path === 'apps'
  const channels = path === 'channels'
  const lookup = path === 'lookup'
  const saving = !!body.changes
  busy = true
  if (lookup) {
    text('lookup', 'Đang tìm…')
    el('reference').readOnly = true
  }
  if (settings) {
    el('fields').inert = true
    text('network', saving ? 'Đang lưu…' : 'Đang tải…')
  }
  lockControls()
  clearTimeout(timer)
  const abort = new AbortController()
  const timeout = setTimeout(() => abort.abort(), lookup ? 11000 : 7000)
  try {
    const response = await fetch('/' + path, {
      method:'POST', credentials:'same-origin', cache:'no-store', signal:abort.signal,
      headers:{'Content-Type':'application/json','X-Nhac-Con':'1'}, body:JSON.stringify(body)
    })
    const data = await response.json()
    connection(true)
    if (response.status === 202) {
      text('check', data.check)
      welcome(true)
    } else if (response.status === 401) {
      if (pending || state) say('Liên kết đã bị từ chối, hết hạn hoặc bị thu hồi.')
      welcome(false)
    } else if (response.status === 429) {
      say('Đã nhập sai 5 lần. Chờ 30 giây rồi tạo mã mới trên TV.')
    } else if (response.status === 409) {
      if (channels || lookup) say('Danh sách đã thay đổi. Nhấn Tải lại để kiểm tra.')
      else if (settings) markStale()
      else say('Dữ liệu đã thay đổi. Hãy kiểm tra lại trước khi chọn.')
    } else if (response.status === 403) {
      say(channels || lookup ? 'Tên kênh không hợp lệ. Hãy kiểm tra lại.' :
        settings ? 'Không thể lưu lựa chọn này. Hãy tải lại.' : 'Kiểm tra mã hoặc tạo mã mới trên TV.')
    } else if (!response.ok) {
      connection(false)
    } else if (lookup) {
      state.nonce = data.nonce
      showName(data.title, data.title ? 'Đã tìm thấy kênh. Hãy kiểm tra tên trước khi chặn.' :
        data.valid ? 'Chưa lấy được tên từ YouTube. Bạn có thể nhập tên trên TV.' :
        'Hãy nhập link trang kênh hoặc @tên_kênh. Bạn cũng có thể nhập tên hiển thị bên dưới.')
    } else if (path === 'forget') {
      welcome(false)
      say('Đã ngắt liên kết.')
    } else {
      if (channels) {
        const entering = page !== 'channels'
        if (entering) switchPage('channels')
        renderChannels(data.channelList)
        if (entering) window.scrollTo(0,0)
        if (body.action === 'block') clearChannel()
        if (body.action) say(body.action === 'block' ? 'Đã thêm vào danh sách chặn.' : 'Đã bỏ chặn kênh.')
      } else if (settings) {
        switchPage(path, data)
        if (!saving) window.scrollTo(0, 0)
      }
      render(data)
      if (path === 'action' || saving) say('Đã cập nhật trên TV.')
    }
  } catch (_) {
    if (lookup) showName('', 'Tra cứu bị gián đoạn. Khi TV kết nối lại, bạn có thể nhập tên tay.')
    connection(false)
  } finally {
    busy = false
    if (lookup) {
      text('lookup', 'Tra cứu')
      el('reference').readOnly = false
    }
    el('fields').inert = false
    clearTimeout(timeout)
    lockControls()
    if (!document.hidden && (state || pending || !online))
      timer = setTimeout(() => request('state'), pending ? 1600 : 5000)
  }
}
function markStale() {
  stale = true
  text('explain', 'Cài đặt hoặc ngày trên TV đã thay đổi. Tải lại để kiểm tra trước khi sửa.')
  el('explain').classList.add('notice')
  say('Chưa lưu. Hãy tải lại cài đặt từ TV.')
}
function add(container, tag, label, kind) {
  const node = document.createElement(tag)
  if (label) node.textContent = label
  if (kind) node.className = kind
  container.appendChild(node)
  return node
}
function section(column, title) {
  const section = add(column, 'section', '', 'options')
  add(section, 'h2', title)
  return section
}
const minutes = n => !n ? 'Tắt' : n < 60 ? n + ' phút' :
  Math.floor(n / 60) + ' giờ' + (n % 60 ? ' ' + (n % 60) + ' phút' : '')
const seconds = n => n + ' giây'
const clock = n => pad(Math.floor(n / 60)) + ':' + pad(n % 60)
function input(group, key, title, choices, label = minutes) {
  const original = form.values[key]
  const row = add(group, 'label', '', 'option')
  add(row, 'span', title)
  const control = add(row, choices ? 'select' : 'input')
  control.name = key
  if (choices) {
    for (const n of choices) control.add(new Option(label(n), n))
    if (!choices.includes(original)) control.add(new Option(label(original), original))
    control.value = original
  } else {
    control.type = 'checkbox'
    control.checked = original
  }
  control.onchange = () => {
    const value = choices ? Number(control.value) : control.checked
    if (value === original) delete changes[key]
    else changes[key] = value
    row.classList.toggle('changed', value !== original)
    if (page === 'apps') countApps()
    lockControls()
  }
  return control
}
function timeFields(left, right) {
  const limits = Array.from({length:25}, (_, i) => i * 15)
  const times = Array.from({length:96}, (_, i) => i * 15)
  const limit = (box, key, title) => input(box, key, title, limits, n => n ? minutes(n) : 'Không giới hạn')
  const week = section(left, 'Lịch hằng tuần')
  for (const d of [2,3,4,5,6,7,1]) limit(week, 'schedule.day.' + d, d === 1 ? 'Chủ nhật' : 'Thứ ' + d)
  const holiday = section(left, 'Ngày lễ')
  input(holiday, 'holidayMode', 'Chế độ', [0,1,2], n => ['Tắt','Chỉ hôm nay','Bật dài ngày'][n])
  limit(holiday, 'schedule.holiday', 'Hạn mức')
  const windows = section(right, 'Khung giờ cấm')
  for (const [key,title] of [['BED','Giờ đi ngủ'],['NOON','Nghỉ trưa'],['STUDY','Giờ học tối']]) {
    const box = add(windows, 'div', '', 'window')
    input(box, key + '.enabled', title)
    const range = add(box, 'div', '', 'range')
    input(range, key + '.start', 'Từ', times, clock)
    input(range, key + '.end', 'Đến', times, clock)
    input(box, key + '.skip', 'Bỏ qua vào ngày lễ')
  }
  add(windows,'p','Giờ kết thúc sớm hơn giờ bắt đầu sẽ tính sang ngày hôm sau. Hai mốc trùng nhau sẽ không chặn.', 'fine')
  const rest = section(right, 'Nghỉ mắt và lời nhắc')
  input(rest, 'session', 'Nghỉ sau mỗi', [0,15,30,45,60])
  input(rest, 'rest', 'Thời gian nghỉ', [1,3,5,10])
  input(rest, 'warning', 'Nhắc trước', [0,3,5,10])
  input(rest, 'popup', 'Tự ẩn lời nhắc', [3,5,8,10], seconds)
}
function countApps() {
  const n = form.apps.filter(app => {
    const key = 'app.' + app.pkg
    return key in changes ? changes[key] : form.values[key]
  }).length
  text('selectedCount', 'Đã chọn ' + n + ' / ' + form.apps.length)
}
function appFields(left, right) {
  const list = section(left, 'Dùng chung hạn mức')
  list.querySelector('h2').id = 'selectedCount'
  countApps()
  if (!form.apps.length) add(list, 'p', 'Chưa tìm thấy ứng dụng phù hợp.')
  const names = form.apps.map(app => app.label)
  for (const app of form.apps) {
    const item = input(list, 'app.' + app.pkg, app.label)
    if (names.indexOf(app.label) !== names.lastIndexOf(app.label))
      add(item.previousSibling, 'small', app.pkg)
  }
  const yt = section(right, 'YouTube')
  input(yt, 'shorts', 'Chặn YouTube Shorts')
  input(yt, 'channels', 'Chặn kênh YouTube')
  input(yt, 'hold', 'Giữ OK để chặn nhanh', [2,3,5], seconds)
  input(yt, 'pause', 'Hiện nút chặn khi tạm dừng')
  if (!form.access) add(yt, 'p', 'Cần bật Trợ năng trên TV để chặn Shorts và kênh.', 'notice')
  if (!form.media) add(yt, 'p', 'Cần bật Truy cập thông báo trên TV để nhận diện kênh.', 'notice')
  add(yt, 'button', 'Quản lý kênh YouTube', 'plain').onclick = () => openPage('channels')
}
function switchPage(next, data) {
  page = next
  form = data ? {...data.settings, date:data.date} : null
  changes = {}
  stale = false
  el('fields').textContent = ''
  el('explain').classList.remove('notice')
  for (const button of el('tabs').children)
    button.setAttribute('aria-pressed', String(button.dataset.page === page))
  if (next !== 'channels') {
    clearChannel()
    channelData = null
    el('channelList').textContent = ''
  }
  show('channelPage', next === 'channels')
  show('panel', next === 'home')
  show('editor', !!form)
  if (!form) return
  const time = page === 'time'
  text('sectionTitle', time ? 'Thời gian' : 'Ứng dụng')
  text('explain', time ? 'Hạn mức mỗi ngày tính theo giờ trên TV.' : 'Các ứng dụng được chọn dùng chung giờ xem và lịch nghỉ.')
  const left = add(el('fields'), 'div')
  const right = add(el('fields'), 'div')
  if (time) timeFields(left, right)
  else appFields(left, right)
}
function openPage(next) {
  if (!state || busy || !online) return
  if (Object.keys(changes).length && !window.confirm('Bỏ các thay đổi chưa lưu?')) return
  show('message', false)
  if (next === 'home') {
    switchPage('home')
    window.scrollTo(0,0)
    request('state')
  } else request(next)
}
el('tabs').onclick = event => {
  const next = event.target.dataset.page
  if (next && next !== page) openPage(next)
}
el('reload').onclick = () => openPage(page)
el('save').onclick = () => {
  if (!form || !online || stale || busy || !Object.keys(changes).length) return
  request(page, {changes, nonce:state.nonce, date:form.date, revision:form.revision})
}

let channelData = null
function clearChannel() {
  el('reference').value = ''
  el('channelName').value = ''
  text('lookupNote', '')
  show('channelResult', false)
}
function proposedName() {
  return el('channelName').value.trim().replace(/\s+/gu, ' ').normalize('NFC')
}
function checkName() {
  const name = proposedName()
  const duplicate = channelData && channelData.names.includes(name)
  text('block', duplicate ? 'Kênh đã có trong danh sách' : 'Chặn kênh')
  el('block').disabled = !name || duplicate || busy || !online || !channelData
}
function showName(name, note) {
  show('channelResult', true)
  text('lookupNote', note)
  el('channelName').value = name
  checkName()
}
function renderChannels(data) {
  channelData = data
  const notices = []
  if (!data.enabled) notices.push('Chặn kênh đang tắt. Bật trong mục Ứng dụng để áp dụng danh sách.')
  if (!data.access || !data.media) notices.push('Kiểm tra quyền Trợ năng và Truy cập thông báo trên TV.')
  text('channelStatus', notices.join(' ') || 'Đang áp dụng trên YouTube TV')
  el('channelStatus').classList.toggle('notice', !notices.length)
  text('channelCount', 'Đã chặn · ' + data.names.length)
  const list = el('channelList')
  list.textContent = ''
  if (!data.names.length) add(list, 'p', 'Chưa có kênh nào trong danh sách.', 'fine')
  for (const name of data.names) {
    const row = add(list, 'div', '', 'blocked')
    add(row, 'bdi', name)
    const remove = add(row, 'button', 'Bỏ chặn', 'plain')
    remove.setAttribute('aria-label', 'Bỏ chặn ' + name)
    remove.onclick = () => askChannel('unblock', name)
  }
}
function askChannel(action, name) {
  if (!state || !channelData || busy || !online || !name) return
  if (action === 'block' && /^(?:https?:\/\/|(?:www\.|m\.)?youtube\.com\/)/i.test(name))
    return say('Hãy dán link vào ô Tra cứu và kiểm tra tên hiển thị.')
  const title = action === 'block' ? 'Chặn kênh này?' : 'Bỏ chặn kênh này?'
  const info = '“' + name + '”\n' + (action === 'block'
    ? 'TV sẽ chặn các kênh có đúng tên này khi tính năng chặn kênh đang bật.'
    : 'Tên này sẽ được xóa khỏi danh sách chặn trên TV.')
  const payload = {action, name, revision:channelData.revision, date:state.date, nonce:state.nonce}
  if (!el('ask').showModal) {
    if (window.confirm(title + '\n' + info)) request('channels', payload)
    return
  }
  text('question', title)
  text('details', info)
  confirmAction = payload
  el('ask').showModal()
}
el('reference').oninput = () => {
  el('channelName').value = ''
  show('channelResult', false)
}
el('searchChannel').onsubmit = event => {
  event.preventDefault()
  const input = el('reference').value.trim()
  if (!input || busy || !online || !state) return
  show('channelResult', false)
  request('lookup', {input, nonce:state.nonce})
}
el('manual').onclick = () => {
  showName('', 'Nhập đúng tên hiển thị dưới video YouTube.')
  el('channelName').focus()
}
el('channelName').oninput = checkName
el('channelResult').onsubmit = event => {
  event.preventDefault()
  if (!el('block').disabled) askChannel('block', proposedName())
}
el('refreshChannels').onclick = () => request('channels')

function send(action) {
  if (!online || !state || busy) return
  request(action === 'forget' ? 'forget' : 'action', {action, nonce:state.nonce, date:state.date})
}
const questions = {
  free:['Cho xem tự do hôm nay?', 'Hạn mức ngày sẽ tạm dừng. Lịch ngày mai được giữ nguyên.'],
  reset:['Đặt lại theo lịch?', 'Xóa thời gian đã xem, giờ cộng thêm và quyền xem tự do hôm nay.'],
  forget:['Ngắt liên kết?', 'Lần sau bạn cần ghép nối lại trên TV.']
}
el('controls').addEventListener('click', event => {
  const action = event.target.dataset.action
  if (!action || busy || !state || !online) return
  if (!questions[action]) return send(action)
  const [title, details] = questions[action]
  if (!el('ask').showModal) {
    if (window.confirm(title + ' ' + details)) send(action)
    return
  }
  text('question', title)
  text('details', details)
  confirmAction = {action, date:state.date, nonce:state.nonce}
  el('ask').showModal()
})
el('cancel').onclick = () => el('ask').close()
el('confirm').onclick = () => {
  el('ask').close()
  if (!state || confirmAction.date !== state.date || confirmAction.nonce !== state.nonce || !online || busy)
    return say('Vui lòng kiểm tra và chọn lại.')
  if (confirmAction.name) request('channels', confirmAction)
  else send(confirmAction.action)
}
el('entry').onsubmit = event => {
  event.preventDefault()
  const code = el('code').value
  if (/^[0-9]{6}$/.test(code)) {
    el('code').value = ''
    request('pair', {code})
  }
}
el('retry').onclick = () => request('state')
document.addEventListener('visibilitychange', () => {
  clearTimeout(timer)
  if (!document.hidden) request('state')
})
setInterval(renderClock, 1000)
request('state')
