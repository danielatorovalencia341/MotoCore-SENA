import React from 'react';
export function Header({onLogout}) {return <header><strong>MotoCore</strong><button onClick={onLogout}>Cerrar sesión</button></header>}
export function Navbar({pages,current,onNavigate}) {return <nav aria-label="Menú principal">{pages.map(page=><button key={page} aria-current={current===page?'page':undefined} onClick={()=>onNavigate(page)}>{page}</button>)}</nav>}
export function Footer(){return <footer>MotoCore · Proyecto formativo SENA</footer>}
export function Loading(){return <p role="status">Cargando información...</p>}
export function Notificacion({message}){return message?<p role="status" className="notice">{message}</p>:null}
export function Modal({children,onCancel,onConfirm}){return <div className="overlay"><section role="dialog" aria-modal="true" aria-label="Confirmación"><p>{children}</p><button onClick={onCancel}>Cancelar</button><button onClick={onConfirm}>Confirmar</button></section></div>}
