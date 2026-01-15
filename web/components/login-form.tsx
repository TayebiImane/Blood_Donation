"use client"

import Link from "next/link";
import { Button } from "./ui/button";
import { Input } from "./ui/input";
import { Loader, Lock, Mail } from "lucide-react";
import { useState } from "react";
import { toast } from "sonner";
import { useRouter } from "next/navigation";
import { createSession } from "@/lib/session";
import { API_URL } from "@/lib/constants";

export default function LoginForm() {
    const [email, setEmail] = useState("")
    const [password, setPassword] = useState("")
    const [loading, setLoading] = useState(false)
    const router = useRouter()
    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()
        if (!email || !password) {
            toast.error("Please fill in all fields")
            return
        }
        try {
            setLoading(true)
            const res = await fetch(API_URL + "/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({ emailOrUsername: email, password }),
            });
            const data = await res.json()
            if (!res.ok || data.error) {
                toast.error(data.message ? data.message : (data.error || "Login failed. Please try again."))
                return
            }
            await createSession({
                user: {
                    id: data.id,
                    role: data.role,
                    username: data.username,
                    email: data.email,
                },
                accessToken: data.token,
            });
            toast.success("Login successful!")
            router.push(data.role === "hospital" ? "/dashboard/hospital" : "/dashboard")
        } catch (error) {
            toast.error(error instanceof Error ? error.message : "Login failed. Please try again.")
        } finally {
            setLoading(false)
        }
    }
    return (
        <div className="bg-white rounded-2xl shadow-lg border border-border p-8">
            <h1 className="text-3xl font-bold text-center mb-2">Welcome Back</h1>
            <p className="text-center text-muted-foreground mb-8">Sign in to your account</p>

            <form className="space-y-4">
                <div>
                    <label className="block text-sm font-medium mb-2">Email Address</label>
                    <div className="relative">
                        <Mail className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                        <Input
                            type="email"
                            placeholder="your@email.com"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            className="pl-10"
                        />
                    </div>
                </div>

                <div>
                    <label className="block text-sm font-medium mb-2">Password</label>
                    <div className="relative">
                        <Lock className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                        <Input
                            type="password"
                            placeholder="••••••••"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            className="pl-10"
                        />
                    </div>
                </div>

                <div className="flex items-center justify-between text-sm">
                    <div />
                    <a href="#" className="text-primary hover:underline">
                        Forgot password?
                    </a>
                </div>

                <Button onClick={handleSubmit} disabled={loading} className="w-full bg-primary hover:bg-primary/90 text-white py-2">{loading ? <><Loader className="w-4 h-4 animate-spin" /> Loading</> : "Sign In"}</Button>
            </form>

            {/* Sign Up Link */}
            <p className="text-center text-sm text-muted-foreground mt-8">
                Don&apos;t have an account?{" "}
                <Link href="/signup" className="text-primary font-semibold hover:underline">
                    Sign Up
                </Link>
            </p>
        </div>
    )
}