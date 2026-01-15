"use client"

import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { BloodTypeBadge } from "@/components/blood-type-badge"
import { LogOut, Clock, Loader, X } from "lucide-react"
import { useState } from "react";
import { Donation, User } from "@/lib/types"
import { deleteSession } from "@/lib/session"
import { toast } from "sonner"
import { API_URL } from "@/lib/constants"
import { useRouter } from "next/navigation"


export default function UserDashboardTabs({ user, donations, cooldownInfo }: { user: User, donations: Donation[], cooldownInfo: { remainingDays: number; progress: number; canDonate: boolean } }) {
    const [activeTab, setActiveTab] = useState("overview")
    const [loading, setLoading] = useState(false)
    const router = useRouter();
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

    const handleCancelDonation = async (donationId: number) => {
        try {
            setLoading(true)
            const res = await fetch(API_URL + "/donations/" + donationId, {
                method: "DELETE",
            })
            if (!res.ok) {
                toast.error("Failed to cancel donation")
                return
            }
            toast.success("Donation request cancelled.")
            router.refresh()
        } catch {
            toast.error("Failed to cancel donation. Please try again.")
        } finally {
            setLoading(false)
        }
    }


    return (
        <div className="bg-white rounded-xl shadow-md border border-border overflow-hidden">
            <div className="flex border-b border-border overflow-x-auto">
                {[
                    { id: "overview", label: "Overview" },
                    { id: "donations", label: "My Donations" },
                    { id: "profile", label: "Profile" },
                ].map((tab) => (
                    <button
                        key={tab.id}
                        onClick={() => setActiveTab(tab.id)}
                        className={`px-6 cursor-pointer py-4 font-medium border-b-2 transition-colors whitespace-nowrap ${activeTab === tab.id
                            ? "border-primary text-primary"
                            : "border-transparent text-muted-foreground hover:text-foreground"
                            }`}
                    >
                        {tab.label}
                    </button>
                ))}
            </div>

            <div className="p-8">
                {activeTab === "overview" && (
                    <div className="space-y-6">
                        <div>
                            <h2 className="text-xl font-semibold mb-4">Donation Cooldown</h2>

                            <div className="bg-secondary/30 border-primary/5 border rounded-lg p-6">
                                <div className="flex items-center gap-4">
                                    <Clock className="w-8 h-8 text-primary" />

                                    <div className="flex-1">
                                        <p className="text-sm text-muted-foreground mb-2">
                                            {cooldownInfo.canDonate
                                                ? "You are eligible to donate"
                                                : "Next eligible donation"}
                                        </p>

                                        <div className="w-full bg-border rounded-full h-2">
                                            <div
                                                className="bg-primary rounded-full h-2 transition-all"
                                                style={{ width: `${cooldownInfo.progress}%` }}
                                            />
                                        </div>

                                        <p className="text-sm text-muted-foreground mt-2">
                                            {cooldownInfo.canDonate
                                                ? "You can donate now 🎉"
                                                : `${cooldownInfo.remainingDays} days remaining`}
                                        </p>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                )}

                {activeTab === "donations" && (
                    <div className="space-y-4">
                        {donations.length > 0 ? donations.map((donation) => (
                            <div
                                key={donation.id}
                                className="flex items-center justify-between p-4 border border-border rounded-lg"
                            >
                                <div className="flex items-center gap-4">
                                    <BloodTypeBadge type={donation.annonce.bloodType} size="md" />
                                    <div>
                                        <p className="font-medium">{donation.annonce.hospital.hospital_nom}</p>
                                        <p className="text-sm text-muted-foreground">{new Date(donation.applicationDate).toLocaleDateString()} at {new Date(donation.applicationDate).toLocaleTimeString("en-US", { hour: "2-digit", minute: "2-digit" })}</p>
                                    </div>
                                </div>
                                <div className="flex items-center gap-2">
                                    {!donation.confirmed && <Badge onClick={() => handleCancelDonation(donation.id)} variant={"outline"} className="text-primary cursor-pointer hover:bg-secondary transition-all duration-300">{loading ? <><Loader className="w-4 h-4" /> Loading</> : <><X className="w-4 h-4" /> Cancel Request</>}</Badge>}
                                    <Badge className={donation.confirmed ? "bg-green-100 text-green-700" : "bg-yellow-100 text-yellow-700"}>{donation.confirmed ? "Completed" : "Pending"}</Badge>
                                </div>
                            </div>
                        )) : <p className="text-muted-foreground">You didn&apos;t make any donations yet.</p>}
                    </div>
                )}

                {activeTab === "profile" && (
                    <div className="space-y-6 max-w-2xl">
                        <div>
                            <h2 className="text-xl font-semibold mb-4">Personal Information</h2>
                            <div className="space-y-4">
                                {[
                                    { label: "Full Name", value: user.username },
                                    { label: "Email", value: user.email },
                                    { label: "Phone", value: user.phoneNumber },
                                    { label: "Blood Type", value: user.bloodType },
                                    { label: "City", value: user.location.ville },
                                ].map((field, idx) => (
                                    <div key={idx} className="flex justify-between items-center py-2 border-b border-border">
                                        <span className="text-muted-foreground">{field.label}</span>
                                        <span className="font-medium">{field.value}</span>
                                    </div>
                                ))}
                            </div>
                        </div>
                        <div className="flex gap-4">
                            <Button onClick={handleLogout} disabled={loading} variant="ghost" className="gap-2 text-primary">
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
                        </div>
                    </div>
                )}
            </div>
        </div>
    )
}