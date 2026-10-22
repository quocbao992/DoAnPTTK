export const storage = {
  getToken: () => localStorage.getItem("auth_token"),
  setToken: (token) => localStorage.setItem("auth_token", token),
  removeToken: () => localStorage.removeItem("auth_token"),
  getUser: () => JSON.parse(localStorage.getItem("user_info") || "null"),
  setUser: (user) => localStorage.setItem("user_info", JSON.stringify(user)),
  clear: () => localStorage.clear()
};
