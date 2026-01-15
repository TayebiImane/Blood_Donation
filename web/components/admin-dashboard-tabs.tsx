"use client"

import { useState } from "react"
import { Badge } from "@/components/ui/badge"
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from "recharts"
import { Request, User } from "@/lib/types"


export default function AdminDashboardTabs({ users, requests }: { users: User[], requests: Request[] }) {
    const [activeTab, setActiveTab] = useState("overview")
    const monthNames = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]

    const donorsCount = users.filter(u => u.role === "user").length

    const chartData = monthNames.map((month, monthIndex) => {
        const requestsInMonth = requests.filter(r => {
            const date = new Date(r.requestDate)
            return date.getMonth() === monthIndex
        })

        const fulfilledInMonth = requestsInMonth.filter(
            r => r.status === "done"
        )

        return {
            name: month,
            requests: requestsInMonth.length,
            donors: donorsCount,
            fulfilled: fulfilledInMonth.length,
        }
    }).filter(item => item.requests > 0 || item.fulfilled > 0)

    return (
        <div className="bg-white rounded-xl shadow-md border border-border overflow-hidden" >
            <div className="flex border-b border-border overflow-x-auto">
                {["Overview", "Users", "Hospitals", "Requests"].map((tab) => (
                    <button
                        key={tab}
                        onClick={() => setActiveTab(tab.toLowerCase())}
                        className={`px-6 py-4 font-medium border-b-2 transition-colors whitespace-nowrap ${activeTab === tab.toLowerCase()
                            ? "border-primary text-primary"
                            : "border-transparent text-muted-foreground hover:text-foreground"
                            }`}
                    >
                        {tab}
                    </button>
                ))}
            </div>

            <div className="p-8">
                {activeTab === "overview" && (
                    <div className="space-y-8">
                        <div>
                            <h2 className="text-xl font-semibold mb-4">Statistics</h2>
                            <ResponsiveContainer width="100%" height={300}>
                                <BarChart data={chartData}>
                                    <CartesianGrid strokeDasharray="3 3" />
                                    <XAxis dataKey="name" />
                                    <YAxis />
                                    <Tooltip />
                                    <Legend />
                                    <Bar dataKey="requests" fill="#D21F3C" name="Requests" />
                                    <Bar dataKey="donors" fill="#98c1d9" name="Donors" />
                                    <Bar dataKey="fulfilled" fill="#06a77d" name="Fulfilled" />
                                </BarChart>
                            </ResponsiveContainer>
                        </div>
                    </div>
                )}

                {activeTab === "users" && (
                    <div className="space-y-4">
                        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                            {users.filter(user => user.role === "user").map((user, idx) => (
                                <div key={idx} className="border border-border rounded-lg p-4 flex justify-between">
                                    <div>
                                        <p className="font-medium">{user.username}</p>
                                        <p className="text-sm text-muted-foreground">{user.email}</p>
                                    </div>
                                    <div className="flex items-center justify-between mt-3">
                                        <div />
                                        <Badge
                                            className={
                                                "bg-green-100 text-green-700"
                                            }
                                        >
                                            Active
                                        </Badge>
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                )}

                {activeTab === "hospitals" && (
                    <div className="space-y-4">
                        {users.filter(user => user.role === "hospital").map((hospital, idx) => (
                            <div key={idx} className="flex items-center justify-between p-4 border border-border rounded-lg">
                                <div>
                                    <p className="font-medium">{hospital.hospital?.hospital_nom}</p>
                                    <p className="text-sm text-muted-foreground">{hospital.location.ville}</p>
                                </div>
                            </div>
                        ))}
                    </div>
                )}

                {activeTab === "requests" && (
                    <div className="space-y-4">
                        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                            {requests.map((request, idx) => (
                                <div key={idx} className="border border-border rounded-lg p-4 flex justify-between">
                                    <div>
                                        <p className="font-medium">Request ID: {request.id}</p>
                                        <p className="text-sm text-muted-foreground">Blood Type: {request.bloodType}</p>
                                    </div>
                                    <div className="flex items-center justify-between mt-3">
                                        <div />
                                        <Badge
                                            className={
                                                request.status === "done" ? "bg-green-100 text-green-700" : "bg-yellow-100 text-yellow-700"
                                            }
                                        >
                                            {request.status === "done" ? "Fulfilled" : "Pending"}
                                        </Badge>
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                )}
            </div>
        </div>
    )
}