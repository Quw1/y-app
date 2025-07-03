import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { api } from "@/lib/api";
import { useNavigate } from "react-router-dom";
import InfoModal from "@/components/InfoModal";
import { AlertCircleIcon } from "lucide-react";
import { Alert, AlertTitle } from "@/components/ui/alert";

export default function SignUpPage() {
    const [form, setForm] = useState({ username: "", password: "", displayName: "" });
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const navigate = useNavigate();
    const [modalOpen, setModalOpen] = useState(false);

    const handleChange = (e) => {
        setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError("");

        try {
            await api.post("/users", form);
            setModalOpen(true);
        } catch (err) {
            setError(err?.response?.data?.message || "Signup failed.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="min-h-screen flex items-center justify-center bg-gray-50 px-4">
            <InfoModal
                isOpen={modalOpen}
                onClose={() => setModalOpen(false)}
                title="Account Created"
                description="Your account was successfully created. Would you like to proceed to login?"
                confirmText="Go to Login"
                onConfirm={() => {
                    setModalOpen(false);
                    navigate("/login");
                }}
            />
            <Card className="w-full max-w-md shadow">
                <CardHeader>
                    <CardTitle className="text-xl font-bold">Create an account</CardTitle>
                </CardHeader>
                <CardContent className="space-y-4">

                    <form className="space-y-4" onSubmit={handleSubmit}>
                        <div>
                            <Label className="pb-2" htmlFor="displayName">Display Name</Label>
                            <Input
                                id="displayName"
                                name="displayName"
                                type="text"
                                value={form.displayName}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div>
                            <Label className="pb-2" htmlFor="username">Username</Label>
                            <Input
                                id="username"
                                name="username"
                                type="text"
                                value={form.username}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div>
                            <Label className="pb-2" htmlFor="password">Password</Label>
                            <Input
                                id="password"
                                name="password"
                                type="password"
                                value={form.password}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        {error && <Alert variant="destructive">
                            <AlertCircleIcon />
                            <AlertTitle>{error}</AlertTitle>
                        </Alert>}

                    <Button type="submit" className="w-full" disabled={loading}>
                        {loading ? "Signing up..." : "Sign Up"}
                    </Button>
                </form>
                <p className="text-center text-sm text-gray-600">
                    Already have an account?{" "}
                    <a href="/login" className="text-blue-600 hover:underline">
                        Log in
                    </a>
                </p>
            </CardContent>
        </Card>
        </div >
    );
}
