const TOKEN_KEY = 'notion_cms_token';
const USER_KEY = 'notion_cms_user';

export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setToken = (token) => localStorage.setItem(TOKEN_KEY, token);
export const removeToken = () => localStorage.removeItem(TOKEN_KEY);

export const getUser = () => {
  const user = localStorage.getItem(USER_KEY);
  try {
    return user ? JSON.parse(user) : null;
  } catch (e) {
    return null;
  }
};

export const setUser = (user) => localStorage.setItem(USER_KEY, JSON.stringify(user));
export const removeUser = () => localStorage.removeItem(USER_KEY);

export const isAuthenticated = () => !!getToken();

export const logout = () => {
  removeToken();
  removeUser();
  window.location.href = '/login';
};

export const handleOAuthRedirect = () => {
  const urlParams = new URLSearchParams(window.location.search);
  const token = urlParams.get('token');
  const error = urlParams.get('error');

  if (error) {
    return { error };
  }

  if (token) {
    setToken(token);
    window.history.replaceState({}, document.title, window.location.pathname);
    return { token };
  }

  return {};
};
