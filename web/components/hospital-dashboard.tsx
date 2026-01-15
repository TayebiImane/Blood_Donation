"use client"

import { useState } from "react"
import { BloodTypeBadge } from "@/components/blood-type-badge"
import { Check, Loader, Mars, Plus, Venus, X } from "lucide-react"
import { API_URL } from "@/lib/constants"
import { Donor, Request } from "@/lib/types"
import { toast } from "sonner"
import { Button } from "./ui/button"
import { useRouter } from "next/navigation"
import Link from "next/link"
import { Badge } from "./ui/badge"


export default function HospitalDashboardTabs({ donors, units, requests }: { donors: Donor[], units: number, requests: Request[] }) {
    const [activeTab, setActiveTab] = useState("overview")
    const [loading, setLoading] = useState(false);
    const router = useRouter();
    donors = Array.isArray(donors) ? donors : [];
    const fulfilledTimes = donors
        .filter(d => d.confirmed)
        .map(d => {
            const annonce = requests.find(a => a.id === d.annonce.id);
            if (!annonce) return null;

            return (
                new Date(d.applicationDate).getTime() -
                new Date(annonce.requestDate).getTime()
            );
        })
        .filter((time): time is number => time !== null);

    const avgFulfillmentTimeMs =
        fulfilledTimes.length > 0 ? fulfilledTimes.reduce((a, b) => a + b, 0) / fulfilledTimes.length : 0;

    const avgFulfillmentTimeDays =
        avgFulfillmentTimeMs / (1000 * 60 * 60 * 24);


    const handleConfirmDonation = async (donationId: number) => {
        setLoading(true);
        try {
            const res = await fetch(API_URL + "/donations/" + donationId + "/confirm", {
                method: "PUT",
            });
            if (!res.ok) {
                toast.error("Failed to confirm donation");
                return;
            }
            toast.success("Donation confirmed successfully");
            router.refresh();
        } catch {
            toast.error("An error occurred while confirming donation");
        } finally {
            setLoading(false);
        }
    };
    const handleCompleteRequest = async (requestId: number) => {
        setLoading(true);
        try {
            const res = await fetch(API_URL + "/annonces/" + requestId + "/update", {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({ status: "done" }),
            });
            if (!res.ok) {
                toast.error("Failed to complete request");
                return;
            }
            toast.success("Request marked as done");
            router.refresh();
        } catch {
            toast.error("An error occurred while completing request");
        } finally {
            setLoading(false);
        }
    }
    return (
        <div className="bg-white rounded-xl shadow-md border border-border overflow-hidden">
            <div className="flex border-b border-border overflow-x-auto">
                {[
                    { id: "overview", label: "Overview" },
                    { id: "requests", label: "Blood Requests" },
                    { id: "donors", label: "Incoming Donors" },
                ].map((tab) => (
                    <button
                        key={tab.id}
                        onClick={() => setActiveTab(tab.id)}
                        className={`px-6 py-4 cursor-pointer font-medium border-b-2 transition-colors whitespace-nowrap ${activeTab === tab.id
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
                            <h2 className="text-xl font-semibold mb-4">Statistics</h2>
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                <div className="bg-secondary/20 border-primary/5 border rounded-lg p-6">
                                    <p className="text-sm text-muted-foreground mb-2">Average Fulfillment Time</p>
                                    <p className="text-3xl font-bold text-primary">{avgFulfillmentTimeDays.toFixed(2)} day{avgFulfillmentTimeDays > 1 ? "s" : ""}</p>
                                </div>
                                <div className="bg-secondary/20 border-primary/5 border rounded-lg p-6">
                                    <p className="text-sm text-muted-foreground mb-2">Blood Received This Month</p>
                                    <p className="text-3xl font-bold">{units} unit{units > 1 ? "s" : ""}</p>
                                </div>
                            </div>
                        </div>
                    </div>
                )}

                {activeTab === "requests" && (
                    <div className="space-y-4">
                        {requests.length > 0 ? requests.map((req) => (
                            <div key={req.id} className="flex items-center justify-between p-4 border border-border rounded-lg">
                                <div className="flex items-center gap-4">
                                    <BloodTypeBadge type={req.bloodType} size="md" />
                                    <div>
                                        <p className="font-medium">{req.quantity} unit{req.quantity > 1 ? "s" : ""} needed</p>
                                        <p className="text-sm text-muted-foreground">Created: {new Date(req.requestDate).toLocaleDateString()} at {new Date(req.requestDate).toLocaleTimeString("en-US", { hour: '2-digit', minute: '2-digit' })}</p>
                                    </div>
                                </div>
                                {req.status !== "done" ? <Button
                                    className="bg-green-100 text-green-700 hover:bg-green-200 text-sm transition-all duration-200 cursor-pointer"
                                    onClick={() => handleCompleteRequest(req.id)}
                                    disabled={loading}
                                >
                                    {loading ? <><Loader className="animate-spin" /> Loading..</> : <><Check /> Mark as Done</>}
                                </Button> : <Badge
                                    className="bg-blue-100 text-blue-700 text-sm"
                                >
                                    Active
                                </Badge>}
                            </div>
                        )) : <div >
                            <p className="text-muted-foreground mb-3">You haven&apos;t created any blood requests.</p>
                            <Link href="/create-request" className="mt-4"><Button><Plus /> Request Blood</Button></Link>
                        </div>
                        }
                    </div>
                )}

                {activeTab === "donors" && (
                    <div className="space-y-4">
                        {donors.length > 0 ? donors.map((donor) => (
                            <div
                                key={donor.id}
                                className="flex items-center justify-between p-4 border border-border rounded-lg"
                            >
                                <div className="flex items-center gap-4">
                                    <div className="w-10 h-10 rounded-full bg-primary/10 flex items-center justify-center">
                                        {donor.user.sex == "M" ? <Mars className="w-5 h-5 text-primary" /> : <Venus className="w-5 h-5 text-primary" />}
                                    </div>
                                    <div>
                                        <p className="font-medium">{donor.user.username}</p>
                                        <p className="text-muted-foreground">{donor.user.email} - {donor.user.phoneNumber}</p>
                                        <p className="text-sm text-muted-foreground mt-1">
                                            {new Date(donor.applicationDate).toLocaleDateString()} at {new Date(donor.applicationDate).toLocaleTimeString("en-US", { hour: '2-digit', minute: '2-digit' })}
                                        </p>
                                    </div>
                                </div>
                                <div className="flex items-center gap-2">
                                    {!donor.confirmed && <Button onClick={() => handleConfirmDonation(donor.id)} variant={"outline"} className="text-sm text-blue-700 hover:bg-blue-400 cursor-pointer transition-all duration-300">{loading ? <><Loader className="size-4 animate-spin" /> Loading</> : <><Check className="size-4" /> Confirm donation</>}</Button>}
                                    <BloodTypeBadge type={donor.user.bloodType} size="md" />
                                </div>
                            </div>
                        )) : <p className="text-muted-foreground">No incoming donors at the moment.</p>}
                    </div>
                )}
            </div>
        </div>
    )
}