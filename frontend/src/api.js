const BASE=import.meta.env.VITE_API_URL||'/api';
export const token=()=>localStorage.getItem('hiresmart_token');
export const setToken=t=>t?localStorage.setItem('hiresmart_token',t):localStorage.removeItem('hiresmart_token');
export async function request(path, options={}){
 const headers={...(options.body instanceof FormData?{}:{'Content-Type':'application/json'}),...(token()?{Authorization:'Bearer '+token()}:{}),...options.headers};
 const res=await fetch(BASE+path,{...options,headers,body:options.body instanceof FormData?options.body:options.body!==undefined?JSON.stringify(options.body):undefined});
 if(!res.ok){const json=await res.json().catch(()=>({}));throw new Error(json.message||'Request failed ('+res.status+')');}
 if(res.status===204)return null;
 return res.json();
}
export async function downloadResume(id){
 const res=await fetch(BASE+'/resumes/'+id+'/pdf',{headers:{Authorization:'Bearer '+token()}});
 if(!res.ok)throw new Error('Unable to download resume');
 const blob=await res.blob(),url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;
 const header=res.headers.get('Content-Disposition')||'';a.download=header.match(/filename="([^"]+)"/)?.[1]||'resume.pdf';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);
}
