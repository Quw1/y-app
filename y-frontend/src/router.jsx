// src/router.jsx
import { BrowserRouter, Routes, Route, Navigate, useParams } from "react-router-dom";
import LoginPage from "@/pages/auth/LoginPage";
import HomePage from "@/pages";
import { useAuth } from "@/hooks/useAuth";
import UserProfile from "@/pages/users/UserProfile";
import Layout from "@/pages/Layout";
import SearchPage from "@/pages/search/SearchPage";
import DiscoverPage from "@/pages/posts/DiscoverPage";
import SignUpPage from "@/pages/auth/SignUpPage";

function PrivateRoute({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" />;
}


function UserProfileRoute() {
  const { username } = useParams();
  const { user } = useAuth();

  if (username === user.username) {
    return <Navigate to="/profile" replace />;
  }

  return <UserProfile />;
}

export default function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/sign-up" element={<SignUpPage />} />
        <Route
          path="/"
          element={
            <PrivateRoute>
              <Layout>
                <HomePage />
              </Layout>
            </PrivateRoute>
          }
        />
        <Route path="/profile" element={
          <PrivateRoute>
            <Layout>
              <UserProfile />
            </Layout>
          </PrivateRoute>
        } />
        <Route path="/user/:username" element={
          <PrivateRoute>
            <Layout>
              <UserProfileRoute />
            </Layout>
          </PrivateRoute>
        } />
        <Route path="/search" element={
          <PrivateRoute>
            <Layout>
              <SearchPage />
            </Layout>
          </PrivateRoute>
        } />
        <Route path="/discover" element={
          <PrivateRoute>
            <Layout>
              <DiscoverPage />
            </Layout>
          </PrivateRoute>
        } />
      </Routes>
    </BrowserRouter>
  );
}
