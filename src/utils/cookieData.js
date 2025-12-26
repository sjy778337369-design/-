import { useCookies } from "vue3-cookies";
const { cookies } = useCookies();

//获取userName名称对应的信息
export function getUserName() {
  return cookies.get('userName');
}
//设置userName名称对应的值
export function setUserName(value) {
  return cookies.set('userName',value);
}
//删除userName名称对应的值
export function removeUserName() {
  return cookies.remove('userName');
}



//获取userName名称对应的信息
export function getUserId() {
  return cookies.get('userId');
}
//设置userName名称对应的值
export function setUserId(value) {
  return cookies.set('userId',value);
}
//删除userName名称对应的值
export function removeUserId() {
  return cookies.remove('userId');
}

export function getToken() {
  return cookies.get('token');
}
export function setToken(value) {
  return cookies.set('token',value);
}
export function removeToken() {
  return cookies.remove('token');
}