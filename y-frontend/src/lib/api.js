import { API_URL } from "@/config";
import axios from "axios";

export const api = axios.create({
  baseURL: API_URL,
});

export function getAuth () {
  return api.defaults.headers.common["Authorization"]
}

export function setAuth(username, password) {
  const token = btoa(`${username}:${password}`);
  api.defaults.headers.common["Authorization"] = `Basic ${token}`;
}

export function clearAuth() {
  delete api.defaults.headers.common["Authorization"];
}
