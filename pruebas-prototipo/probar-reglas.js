const { JSDOM } = require('jsdom');
const fs = require('fs');
const path = require('path');

function load(file) {
  const html = fs.readFileSync(path.resolve(file), 'utf8');
  const dom = new JSDOM(html, { runScripts: 'dangerously', url: 'http://localhost/', pretendToBeVisual: true });
  const w = dom.window;
  w.confirm = () => true;
  w.alert = () => {};
  w.eval('window.__errs=[]');
  w.addEventListener('error', e => w.__errs.push(String(e.message)));
  return w;
}

const results = { mio: [], melo: [] };
function rec(who, id, desc, ok, detail = '') { results[who].push({ id, desc, ok, detail }); }

// ---------------------------------------------------------------- MIO
function testMio(file) {
  const w = load(file);
  const $ = id => w.document.getElementById(id);
  const ev = c => w.eval(c);
  ev('window.__n=[];(function(){const o=notify;notify=function(m,t){__n.push([m,t||"success"]);return o.apply(this,arguments)}})()');
  const last = () => { const n = w.__n[w.__n.length - 1]; return n ? n[0] : ''; };
  const lastType = () => { const n = w.__n[w.__n.length - 1]; return n ? n[1] : ''; };
  const db = () => ev('db');
  const T = (id, desc, ok, d) => rec('mio', id, desc, !!ok, d);

  T('ARR', 'Carga sin errores de script', w.__errs.length === 0, w.__errs.join('|'));

  const fillBook = (o) => {
    ev('populateBookModalSelects()');
    $('modalEditBookId').value = o.edit || '';
    $('modalBookTitle').value = o.title ?? 'Libro de prueba';
    $('modalBookIsbn').value = o.isbn ?? '';
    $('modalBookPubDate').value = o.date ?? '2020-01-01';
    $('modalBookYear').value = o.year ?? '2020';
    $('modalBookAuthor').value = o.author ?? '1';
    $('modalBookCategory').value = o.cat ?? '1';
  };
  const before = () => db().books.length;

  // RN-01
  let n0 = before(); fillBook({ isbn: '978-0307474728' }); ev('saveBook()');
  T('RN-01a', 'ISBN duplicado con guiones rechazado', before() === n0 && lastType() === 'error', last());
  n0 = before(); fillBook({ isbn: '9780307474728' }); ev('saveBook()');
  T('RN-01b', 'ISBN duplicado SIN guiones rechazado', before() === n0, last());
  n0 = before(); fillBook({ isbn: '978-0307474729' }); ev('saveBook()');
  T('RN-01c', 'ISBN con dígito de control inválido rechazado', before() === n0, last());
  n0 = before(); fillBook({ isbn: '978-0306406157' }); ev('saveBook()');
  T('HU-01', 'Libro válido se registra y queda disponible', before() === n0 + 1 && db().books[0].is_available === true, last());
  n0 = before(); fillBook({ isbn: '', title: '' }); ev('saveBook()');
  T('CA-2a', 'Campos vacíos de libro rechazados', before() === n0, last());

  // RN-02 / HU-02
  const authN = () => db().authors.length;
  const fillAuthor = (code, name, nat) => { $('modalAuthorIsni').value = code; $('modalAuthorName').value = name; $('modalAuthorNationality').value = nat; };
  let a0 = authN(); fillAuthor('0000-0001-2141-4109', 'Otro Autor Distinto', 'Chilena'); ev('saveAuthor()');
  T('RN-02a', 'Código de autor duplicado rechazado', authN() === a0, last());
  a0 = authN(); fillAuthor('0000000121412109'.replace(/^0000000121412109$/, '0000000121414109'), 'Otro Autor Distinto', 'Chilena'); ev('saveAuthor()');
  T('RN-02b', 'Código duplicado sin guiones rechazado', authN() === a0, last());
  a0 = authN(); fillAuthor('0000-0002-1825-0097', 'Josiah Stinson Carberry', 'Estadounidense'); ev('saveAuthor()');
  T('HU-02', 'Autor válido se registra', authN() === a0 + 1, last());
  a0 = authN(); fillAuthor('1234', '', ''); ev('saveAuthor()');
  T('CA-2b', 'Autor con datos vacíos/incorrectos rechazado', authN() === a0, last());

  // RN-03 / HU-03
  const usN = () => db().users.length;
  const fillUser = (d, nm, ph) => { $('modalUserDoc').value = d; $('modalUserName').value = nm; $('modalUserPhone').value = ph; };
  let u0 = usN(); fillUser('1075248911', 'Persona Repetida Gomez', '3001234567'); ev('saveUser()');
  T('RN-03', 'Documento duplicado rechazado', usN() === u0, last());
  u0 = usN(); fillUser('12345', 'Persona Corta Gomez', '3001234567'); ev('saveUser()');
  T('RNF-a', 'Documento de 5 dígitos rechazado', usN() === u0, last());
  u0 = usN(); fillUser('1099887766', 'Persona Nueva Gomez', '300123'); ev('saveUser()');
  T('RNF-b', 'Teléfono de 6 dígitos rechazado', usN() === u0, last());
  u0 = usN(); fillUser('1099887766', 'Persona Nueva Gomez', '3001234567'); ev('saveUser()');
  T('HU-03', 'Usuario válido se registra activo', usN() === u0 + 1 && db().users[db().users.length - 1].is_active === true, last());

  // préstamos
  const setLoan = (user, book, days = 14) => {
    ev('openModal("loanModal")');
    $('modalLoanUserId').value = user; $('modalLoanBookId').value = book; $('modalLoanDays').value = String(days);
  };
  const loanN = () => db().loans.length;
  let l0 = loanN(); setLoan(4, 2); ev('confirmLoan()');
  T('RN-04', 'Préstamo a usuario inactivo rechazado', loanN() === l0, last());
  l0 = loanN(); setLoan(2, 1); ev('confirmLoan()');
  T('RF-05a', 'Préstamo de libro ya prestado rechazado', loanN() === l0, last());
  { const vals=[...$('modalLoanDays').options].map(o=>+o.value); T('RF-05b','Plazo limitado por lista a 1-30 días (no se puede elegir 0 ni 31)', vals.every(v=>v>=1&&v<=30), vals.join(',')); }
  l0 = loanN(); setLoan(2, 2, 14); ev('confirmLoan()');
  const b2 = db().books.find(b => b.id === 2);
  T('HU-05', 'Préstamo válido: libro pasa a no disponible', loanN() === l0 + 1 && b2.is_available === false, last());

  // devolución
  const ln = db().loans.find(l => l.id === 1);
  ev('processReturn(1)');
  T('HU-06a', 'Devolución tardía libera el libro', db().books.find(b => b.id === 1).is_available === true && ln.return_date, last());
  T('HU-06b', 'Devolución tardía queda con estado OVERDUE (contrato Fase 4)', ln.status === 'OVERDUE', 'estado=' + ln.status);
  const newLoan = db().loans.find(l => l.book_id === 2 && l.status === 'ACTIVE');
  ev('processReturn(' + newLoan.id + ')');
  T('HU-06c', 'Devolución a tiempo queda RETURNED', newLoan.status === 'RETURNED', 'estado=' + newLoan.status);
  const prevN = w.__n.length; ev('processReturn(' + newLoan.id + ')');
  T('HU-06d', 'Devolver dos veces el mismo préstamo no hace nada', w.__n.length > prevN && lastType() !== 'success', last());

  // RN-05
  // primero represtar libro 3 y probar baja
  l0 = loanN(); setLoan(2, 3, 14); ev('confirmLoan()');
  ev('toggleDeleteBook(3)');
  T('RN-05a', 'Baja de libro prestado rechazada', db().books.find(b => b.id === 3).is_deleted === false, last());
  const loansBefore = loanN();
  ev('toggleDeleteBook(4)');
  const b4 = db().books.find(b => b.id === 4);
  T('RN-05b', 'Baja de libro disponible es lógica (is_deleted) y conserva historial', b4 && b4.is_deleted === true && loanN() === loansBefore, last());
  // un libro dado de baja no se puede prestar
  l0 = loanN(); setLoan(2, 4, 14); ev('confirmLoan()');
  T('RN-05c', 'Libro dado de baja no se puede prestar', loanN() === l0, last());

  // búsqueda HU-07
  const search = (q) => { $('bookSearch').value = q; ev('renderBooksTable()'); return w.document.getElementById('booksTbody').textContent; };
  let body = search('cien anos');
  T('HU-07a', 'Búsqueda sin tildes ("cien anos") encuentra el libro', /Cien a/i.test(body), body.slice(0, 80));
  body = search('9780307474728');
  T('HU-07b', 'Búsqueda por ISBN sin guiones', /Cien a/i.test(body), body.slice(0, 80));
  body = search('garcia marquez');
  T('HU-07c', 'Búsqueda por autor sin tildes', /Cien a|amor/i.test(body), body.slice(0, 80));

  // HU-08 editar: ISBN duplicado al editar otro libro
  fillBook({ edit: '2', isbn: '978-0132350884', title: 'Don Quijote de la Mancha', date: '1605-01-16', year: '1605', author: '2' }); ev('saveBook()');
  T('HU-08a', 'Editar libro con ISBN de otro libro rechazado', db().books.find(b => b.id === 2).isbn === '978-8424116286', last());
  fillBook({ edit: '2', isbn: '978-8424116286', title: 'Don Quijote Editado', date: '1605-01-16', year: '1605', author: '2' }); ev('saveBook()');
  T('HU-08b', 'Editar libro conservando su ISBN funciona', db().books.find(b => b.id === 2).title === 'Don Quijote Editado', last());

  // XSS
  fillBook({ isbn: '978-0596007126', title: 'Hack <img src=x onerror=window.__x=1> libro' }); ev('saveBook()');
  ev('renderBooksTable()');
  T('SEG', 'Título con HTML se escapa (sin inyección)', !w.__x, last());

  // Backup
  const good = JSON.parse(JSON.stringify(db()));
  const bad1 = JSON.parse(JSON.stringify(good)); bad1.books[1].isbn = bad1.books[2].isbn;
  const r1 = ev('(function(d){try{return JSON.stringify(validateBackupData(d))}catch(e){return "EXC "+e.message}})')(bad1);
  T('BKP-a', 'Copia con ISBN repetido es rechazada', /mismo ISBN|repet|duplic/i.test(r1), r1.slice(0, 160));
  const bad2 = JSON.parse(JSON.stringify(good)); bad2.loans.push({ id: 99, book_id: 999, user_id: 1, loan_date: '2026-01-01', due_date: '2026-01-10', return_date: null, status: 'ACTIVE' });
  const r2 = ev('(function(d){try{return JSON.stringify(validateBackupData(d))}catch(e){return "EXC "+e.message}})')(bad2);
  T('BKP-b', 'Copia con préstamo a libro inexistente es rechazada', !/"valid":true|"ok":true/.test(r2), r2.slice(0, 160));
  const bad3 = JSON.parse(JSON.stringify(good)); const act = bad3.loans.find(l => l.status === 'ACTIVE'); if (act) { bad3.loans.push({ ...act, id: 98 }); }
  const r3 = ev('(function(d){try{return JSON.stringify(validateBackupData(d))}catch(e){return "EXC "+e.message}})')(bad3);
  T('BKP-c', 'Copia con dos préstamos activos del mismo libro es rechazada', !/"valid":true|"ok":true/.test(r3), r3.slice(0, 160));
  const bad4 = JSON.parse(JSON.stringify(good)); const bk = bad4.books.find(b => b.is_available); if (bk) { bk.is_available = false; }
  const r4 = ev('(function(d){try{return JSON.stringify(validateBackupData(d))}catch(e){return "EXC "+e.message}})')(bad4);
  T('BKP-d', 'Copia con disponibilidad inconsistente (libro "prestado" sin préstamo) es rechazada', !/"valid":true|"ok":true/.test(r4), r4.slice(0, 160));

  // persistencia
  T('PER', 'Datos guardados en localStorage', !!w.localStorage.getItem('bibliogestion_fase4_db_v3'), '');
  T('ERR', 'Sin errores de script durante todas las pruebas', w.__errs.length === 0, w.__errs.join('|'));
}

// ---------------------------------------------------------------- MELO
function testMelo(file) {
  const w = load(file);
  const ev = c => w.eval(c);
  const D = () => ev('D');
  const T = (id, desc, ok, d) => rec('melo', id, desc, !!ok, d);
  const msg = () => (w.document.querySelector('main .notice')?.textContent || '').trim();
  const act = (a, id = '') => ev(`action(${JSON.stringify(a)},${JSON.stringify(String(id))})`);
  const submit = (vals) => {
    const f = w.document.querySelector('form');
    for (const [k, v] of Object.entries(vals)) { const el = f.elements[k]; if (el) el.value = String(v); }
    f.dispatchEvent(new w.Event('submit', { bubbles: true, cancelable: true }));
  };
  const errs = () => [...w.document.querySelectorAll('[data-error]')].map(n => n.textContent).filter(Boolean).join(' | ');
  T('ARR', 'Carga sin errores de script', w.__errs.length === 0, w.__errs.join('|'));

  const bookForm = (o) => { act('newbook'); submit({ title: 'Libro de prueba', author_id: 1, isbn: '', publication_year: 2020, category_id: 1, ...o }); };
  let n0 = D().books.length; bookForm({ isbn: '978-0307474728' });
  T('RN-01a', 'ISBN duplicado con guiones rechazado', D().books.length === n0, errs());
  n0 = D().books.length; bookForm({ isbn: '9780307474728' });
  T('RN-01b', 'ISBN duplicado SIN guiones rechazado', D().books.length === n0, errs());
  n0 = D().books.length; bookForm({ isbn: '978-0307474729' });
  T('RN-01c', 'ISBN con dígito de control inválido rechazado', D().books.length === n0, errs());
  n0 = D().books.length; bookForm({ isbn: '978-0306406157' });
  const nb = D().books[D().books.length - 1];
  T('HU-01', 'Libro válido se registra y queda disponible', D().books.length === n0 + 1 && nb.is_available === true, msg());
  n0 = D().books.length; bookForm({ isbn: '', title: '' });
  T('CA-2a', 'Campos vacíos de libro rechazados', D().books.length === n0, errs());

  const authN = () => D().authors.length;
  let a0 = authN(); act('newauthor'); submit({ name: 'Otro Autor', author_code: '0000-0001-2141-4109', nationality: 'Chilena' });
  T('RN-02a', 'Código de autor duplicado rechazado', authN() === a0, errs());
  a0 = authN(); act('newauthor'); submit({ name: 'Otro Autor', author_code: '0000000121414109', nationality: 'Chilena' });
  T('RN-02b', 'Código duplicado sin guiones rechazado', authN() === a0, errs());
  a0 = authN(); act('newauthor'); submit({ name: 'Josiah Stinson Carberry', author_code: '0000-0002-1825-0097', nationality: 'Estadounidense' });
  T('HU-02', 'Autor válido se registra', authN() === a0 + 1, msg());
  a0 = authN(); act('newauthor'); submit({ name: '', author_code: '1234', nationality: '' });
  T('CA-2b', 'Autor con datos vacíos/incorrectos rechazado', authN() === a0, errs());

  const usN = () => D().users.length;
  let u0 = usN(); act('newuser'); submit({ full_name: 'Persona Repetida', document_number: '1075248911', phone: '3001234567' });
  T('RN-03', 'Documento duplicado rechazado', usN() === u0, errs());
  u0 = usN(); act('newuser'); submit({ full_name: 'Persona Corta', document_number: '12345', phone: '3001234567' });
  T('RNF-a', 'Documento de 5 dígitos rechazado', usN() === u0, errs());
  u0 = usN(); act('newuser'); submit({ full_name: 'Persona Nueva', document_number: '1099887766', phone: '300123' });
  T('RNF-b', 'Teléfono de 6 dígitos rechazado', usN() === u0, errs());
  u0 = usN(); act('newuser'); submit({ full_name: 'Persona Nueva', document_number: '1099887766', phone: '3001234567' });
  T('HU-03', 'Usuario válido se registra activo', usN() === u0 + 1 && D().users[D().users.length - 1].is_active === true, msg());

  const loanN = () => D().loans.length;
  const loanForm = (user, book, days = 14) => { act('newloan'); submit({ user_id: user, book_id: book, duration: days }); };
  let l0 = loanN(); loanForm(4, 2);
  T('RN-04', 'Préstamo a usuario inactivo rechazado', loanN() === l0, errs());
  l0 = loanN(); loanForm(2, 1);
  T('RF-05a', 'Préstamo de libro ya prestado rechazado', loanN() === l0, errs());
  l0 = loanN(); loanForm(2, 2, 0);
  T('RF-05b', 'Plazo 0 días rechazado', loanN() === l0, errs());
  l0 = loanN(); loanForm(2, 2, 31);
  T('RF-05c', 'Plazo 31 días rechazado', loanN() === l0, errs());
  l0 = loanN(); loanForm(2, 2, 14);
  T('HU-05', 'Préstamo válido: libro pasa a no disponible', loanN() === l0 + 1 && D().books.find(b => b.id === 2).is_available === false, msg());

  const ret = (id) => { act('return', id); act('confirm'); };
  ret(1);
  const ln = D().loans.find(l => l.id === 1);
  T('HU-06a', 'Devolución tardía libera el libro', D().books.find(b => b.id === 1).is_available === true && ln.return_date, msg());
  T('HU-06b', 'Devolución tardía queda con estado OVERDUE (contrato Fase 4)', ln.status === 'OVERDUE', 'estado=' + ln.status);
  const nl = D().loans.find(l => l.book_id === 2 && l.status === 'ACTIVE');
  ret(nl.id);
  T('HU-06c', 'Devolución a tiempo queda RETURNED', D().loans.find(l => l.id === nl.id).status === 'RETURNED', 'estado=' + D().loans.find(l => l.id === nl.id).status);
  // devolver dos veces: el botón solo existe para ACTIVE; se fuerza la acción
  act('return', nl.id); act('confirm');
  const again = D().loans.find(l => l.id === nl.id);
  T('HU-06d', 'Devolver dos veces el mismo préstamo no cambia nada', again.status === 'RETURNED' && again.return_date === '2026-11-07', `estado=${again.status} fecha=${again.return_date}`);

  loanForm(2, 3, 14);
  act('delete', 3);
  T('RN-05a', 'Baja de libro prestado rechazada', D().books.find(b => b.id === 3).is_deleted === false, msg());
  const lb = loanN();
  act('delete', 4); act('confirm');
  const b4 = D().books.find(b => b.id === 4);
  T('RN-05b', 'Baja de libro disponible es lógica (is_deleted) y conserva historial', b4.is_deleted === true && loanN() === lb, msg());
  l0 = loanN(); loanForm(2, 4, 14);
  T('RN-05c', 'Libro dado de baja no se puede prestar', loanN() === l0, errs());

  const search = (q) => { act('catalog'); const el = w.document.querySelector('#q'); el.value = q; el.dispatchEvent(new w.Event('input', { bubbles: true })); return w.document.querySelector('main table')?.textContent || ''; };
  let body = search('cien anos');
  T('HU-07a', 'Búsqueda sin tildes ("cien anos") encuentra el libro', /Cien a/i.test(body), body.slice(0, 80));
  body = search('9780307474728');
  T('HU-07b', 'Búsqueda por ISBN sin guiones', /Cien a/i.test(body), body.slice(0, 80));
  body = search('garcia marquez');
  T('HU-07c', 'Búsqueda por autor sin tildes', /Cien a|amor/i.test(body), body.slice(0, 80));

  act('edit', 2); submit({ title: 'Don Quijote de la Mancha', author_id: 2, isbn: '978-0132350884', publication_year: 1605, category_id: 1 });
  T('HU-08a', 'Editar libro con ISBN de otro libro rechazado', D().books.find(b => b.id === 2).isbn === '978-8424116286', errs());
  act('edit', 2); submit({ title: 'Don Quijote Editado', author_id: 2, isbn: '978-8424116286', publication_year: 1605, category_id: 1 });
  T('HU-08b', 'Editar libro conservando su ISBN funciona', D().books.find(b => b.id === 2).title === 'Don Quijote Editado', msg());

  bookForm({ isbn: '978-0596007126', title: 'Hack <img src=x onerror=window.__x=1> libro' });
  act('catalog');
  T('SEG', 'Título con HTML se escapa (sin inyección)', !w.__x, '');

  const good = JSON.parse(JSON.stringify(D()));
  const v = (d) => { try { ev('validate')(d); return 'ACEPTADA'; } catch (e) { return 'RECHAZADA: ' + e.message; } };
  const bad1 = JSON.parse(JSON.stringify(good)); bad1.books[1].isbn = bad1.books[2].isbn;
  T('BKP-a', 'Copia con ISBN repetido es rechazada', v(bad1).startsWith('RECHAZADA'), v(bad1));
  const bad2 = JSON.parse(JSON.stringify(good)); bad2.loans.push({ id: 99, book_id: 999, user_id: 1, loan_date: '2026-01-01', due_date: '2026-01-10', return_date: null, status: 'ACTIVE' });
  T('BKP-b', 'Copia con préstamo a libro inexistente es rechazada', v(bad2).startsWith('RECHAZADA'), v(bad2));
  const bad3 = JSON.parse(JSON.stringify(good)); const ac = bad3.loans.find(l => l.status === 'ACTIVE'); if (ac) bad3.loans.push({ ...ac, id: 98 });
  T('BKP-c', 'Copia con dos préstamos activos del mismo libro es rechazada', v(bad3).startsWith('RECHAZADA'), v(bad3));
  const bad4 = JSON.parse(JSON.stringify(good)); const bk = bad4.books.find(b => b.is_available); if (bk) bk.is_available = false;
  T('BKP-d', 'Copia con disponibilidad inconsistente (libro "prestado" sin préstamo) es rechazada', v(bad4).startsWith('RECHAZADA'), v(bad4));

  T('PER', 'Datos guardados en localStorage', !!w.localStorage.getItem('biblioteca-melo-v2'), '');
  T('ERR', 'Sin errores de script durante todas las pruebas', w.__errs.length === 0, w.__errs.join('|'));
}

// Uso: node probar-reglas.js [ruta/al/index.html ...]
// Sin argumentos prueba el prototipo de Juan David. Una ruta que contenga "melo" usa el adaptador de Melo.
const defecto = path.join(__dirname, '..', 'propuestas-prototipo', 'juan-david-romero', 'index.html');
const archivos = process.argv.length > 2 ? process.argv.slice(2) : [defecto];
let fallas = 0;
for (const archivo of archivos) {
  const adaptador = /melo/i.test(archivo) ? 'melo' : 'mio';
  results[adaptador] = [];
  try { (adaptador === 'melo' ? testMelo : testMio)(archivo); }
  catch (e) { rec(adaptador, 'CRASH', 'La bateria se interrumpio', false, e.stack.split('\n').slice(0, 3).join(' ')); }
  const r = results[adaptador];
  console.log(`\n===== ${archivo} : ${r.filter(x => x.ok).length}/${r.length} =====`);
  for (const x of r) console.log(`${x.ok ? 'OK   ' : 'FALLA'} ${x.id.padEnd(7)} ${x.desc}${x.ok ? '' : '  -> ' + x.detail}`);
  fallas += r.filter(x => !x.ok).length;
}
process.exit(fallas ? 1 : 0);
