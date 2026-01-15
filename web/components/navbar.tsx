"use client"

import Link from "next/link"
import { useState } from "react"
import { Menu, X, LogOut, LayoutDashboard, Loader, Droplet, MessageCircle } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Session } from "@/lib/types"
import { deleteSession } from "@/lib/session"
import { toast } from "sonner"

interface NavbarProps {
    session?: Session | null
}

export function Navbar({ session }: NavbarProps) {
    const [loading, setLoading] = useState(false)
    const [mobileMenuOpen, setMobileMenuOpen] = useState(false)
    const isLoggedIn = !!session?.accessToken
    const userType = session?.user.role

    const getDashboardLink = () => {
        if (userType === "hospital") return "/dashboard/hospital"
        if (userType === "admin") return "/dashboard/admin"
        return "/dashboard"
    }

    const handleLogout = async () => {
        try {
            setLoading(true)
            await deleteSession()
            toast.success("Logged out successfully.")
        } catch {
            toast.error("Failed to log out. Please try again.")
        } finally {
            setLoading(false)
        }

    }

    return (
        <nav className="sticky top-0 z-40 bg-white border-b border-border shadow-sm">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                <div className="flex justify-between items-center h-16">
                    <Link href="/" className="flex cursor-pointer items-center gap-2 font-bold text-xl text-primary">
                        <div className="w-8 h-8 bg-primary rounded-lg flex items-center justify-center text-white text-sm font-bold">
                            <Droplet className="w-5 h-5" />
                        </div>
                        LifeLink
                    </Link>

                    <div className="hidden md:flex items-center gap-6">
                        <Link href="/" className="text-foreground hover:text-primary transition-colors text-sm">
                            Home
                        </Link>
                        <Link href="/requests" className="text-foreground hover:text-primary transition-colors text-sm">
                            Find Blood
                        </Link>
                        {isLoggedIn && (
                            <>
                                <Link
                                    href={getDashboardLink()}
                                    className="text-foreground hover:text-primary transition-colors text-sm flex items-center gap-1"
                                >
                                    <LayoutDashboard className="w-4 h-4" />
                                    Dashboard
                                </Link>
                                <Link
                                    href={"/messages"}
                                    className="text-foreground hover:text-primary transition-colors text-sm flex items-center gap-1"
                                >
                                    <MessageCircle className="w-4 h-4" />
                                    Messages
                                </Link>
                            </>
                        )}
                    </div>

                    <div className="hidden md:flex items-center gap-3">
                        {isLoggedIn ? (
                            <Button onClick={handleLogout} variant="ghost" size="sm" className="gap-1">
                                {
                                    !loading ? <>
                                        <LogOut className="w-4 h-4" />
                                        Logout
                                    </>
                                        :
                                        <>
                                            <Loader className="w-4 h-4 animate-spin" />
                                            Logging out
                                        </>
                                }
                            </Button>
                        ) : (
                            <>
                                <Link href="/login">
                                    <Button variant="outline" size="sm">
                                        Login
                                    </Button>
                                </Link>
                                <Link href="/signup">
                                    <Button size="sm" className="bg-primary hover:bg-primary/90 text-white">
                                        Sign Up
                                    </Button>
                                </Link>
                            </>
                        )}
                    </div>

                    <button className="md:hidden p-2" onClick={() => setMobileMenuOpen(!mobileMenuOpen)} aria-label="Toggle menu">
                        {mobileMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
                    </button>
                </div>

                {mobileMenuOpen && (
                    <div className="md:hidden pb-4 space-y-3 border-t border-border pt-4">
                        <Link href="/" className="block px-4 py-2 text-foreground hover:bg-secondary rounded-lg transition-colors">
                            Home
                        </Link>
                        <Link
                            href="/requests"
                            className="block px-4 py-2 text-foreground hover:bg-secondary rounded-lg transition-colors"
                        >
                            Find Blood
                        </Link>
                        {isLoggedIn && (
                            <>
                                <Link
                                    href={getDashboardLink()}
                                    className="px-4 py-2 text-foreground hover:bg-secondary rounded-lg transition-colors flex items-center gap-2"
                                >
                                    <LayoutDashboard className="w-4 h-4" />
                                    Dashboard
                                </Link>
                                <Link
                                    href={"/messages"}
                                    className="px-4 py-2 text-foreground hover:bg-secondary rounded-lg transition-colors flex items-center gap-2"
                                >
                                    <MessageCircle className="w-4 h-4" />
                                    Messages
                                </Link>
                            </>
                        )}
                        <div className="border-t border-border pt-3 space-y-2 px-4">
                            {isLoggedIn ? (
                                <Button onClick={handleLogout} variant="ghost" className="w-full justify-start gap-2">
                                    {
                                        !loading ? <>
                                            <LogOut className="w-4 h-4" />
                                            Logout
                                        </>
                                            :
                                            <>
                                                <Loader className="w-4 h-4 animate-spin" />
                                                Logging out
                                            </>
                                    }
                                </Button>
                            ) : (
                                <>
                                    <Link href="/login" className="block">
                                        <Button variant="outline" className="w-full bg-transparent">
                                            Login
                                        </Button>
                                    </Link>
                                    <Link href="/signup" className="block">
                                        <Button className="w-full bg-primary hover:bg-primary/90 text-white">Sign Up</Button>
                                    </Link>
                                </>
                            )}
                        </div>
                    </div>
                )}
            </div>
        </nav>
    )
}
