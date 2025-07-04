import { useState, useEffect } from "react";
import { api, setAuth, clearAuth } from "@/lib/api";
import { AuthContext } from "@/contexts/AuthContext";

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem("user");
    return saved ? JSON.parse(saved) : null;
  });

  const [authReady, setAuthReady] = useState(false);

  const login = async (username, password) => {
    try {
      setAuth(username, password);
      const res = await api.post("/users/login");
      let userData = res.data;
      userData.password = password;
      setUser(userData);
      localStorage.setItem("user", JSON.stringify(userData));
      return true;
    } catch (err) {
      console.error('Error while login: ', err);
      clearAuth();
      return false;
    }
  };

  const logout = () => {
    clearAuth();
    setUser(null);
    localStorage.removeItem("user");
  };

  useEffect(() => {
    const saved = localStorage.getItem("user");
    if (saved) {
      const { username, password } = JSON.parse(saved);
      setAuth(username, password);
    }
    setAuthReady(true);
  }, []);

  return (
    <AuthContext.Provider value={{ user, login, logout, authReady }}>
      {children}
    </AuthContext.Provider>
  );
};
