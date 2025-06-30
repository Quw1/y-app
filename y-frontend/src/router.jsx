// src/router.jsx
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import LoginPage from "@/pages/auth/LoginPage";
import HomePage from "@/pages";
import { useAuth } from "@/hooks/useAuth";
import UserProfile from "./pages/users/UserProfile";
import Layout from "./pages/Layout";

function PrivateRoute({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" />;
}

export default function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/"
          element={
            <PrivateRoute>
              <HomePage />
            </PrivateRoute>
          }
        />
        <Route path="/user/:username" element={
          <Layout>
            <UserProfile />
          </Layout>
        } />
      </Routes>
    </BrowserRouter>
  );
}
