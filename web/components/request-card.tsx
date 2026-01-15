"use client"

import Link from "next/link"
import { MapPin, Clock, Users, ArrowRight } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Request } from "@/lib/types"

const urgencyConfig = {
    low: { label: "LOW", color: "bg-blue-100 text-blue-700" },
    medium: { label: "MEDIUM", color: "bg-yellow-100 text-yellow-700" },
    critical: { label: "CRITICAL", color: "bg-red-100 text-red-700" },
}

const bloodTypeColors = {
    "O+": "bg-red-100 text-red-700",
    "O-": "bg-red-200 text-red-800",
    "A+": "bg-blue-100 text-blue-700",
    "A-": "bg-blue-200 text-blue-800",
    "B+": "bg-green-100 text-green-700",
    "B-": "bg-green-200 text-green-800",
    "AB+": "bg-purple-100 text-purple-700",
    "AB-": "bg-purple-200 text-purple-800",
}

export function RequestCard({ request }: { request: Request }) {
    const urgencyInfo = urgencyConfig[request.urgentLevel.toLowerCase() as keyof typeof urgencyConfig]
    const bloodColor = bloodTypeColors[request.bloodType as keyof typeof bloodTypeColors] || "bg-gray-100 text-gray-700"

    return (
        <div className="bg-white rounded-xl shadow-md hover:shadow-lg border border-border transition-all hover:border-primary/30 p-6 flex flex-col gap-4">
            <div className="flex flex-col-reverse sm:flex-row items-start justify-between gap-4">
                <div className="flex items-center gap-3 flex-1">
                    <div className={`px-4 py-2 rounded-lg font-bold text-lg ${bloodColor}`}>{request.bloodType}</div>
                    <div className="flex-1">
                        <p className="font-semibold text-foreground text-sm">{request.hospital.hospital_nom}</p>
                        <p className="text-muted-foreground text-xs mt-1">Needed</p>
                    </div>
                </div>
                <Badge className={urgencyInfo?.color}>{urgencyInfo?.label}</Badge>
            </div>

            <div className="space-y-2 text-sm flex-1">
                <div className="flex items-center gap-2 text-muted-foreground">
                    <MapPin className="w-4 h-4 text-primary" />
                    <span>{request.location.ville}</span>
                </div>
                <div className="flex items-center gap-2 text-muted-foreground">
                    <Clock className="w-4 h-4 text-primary" />
                    <span>Deadline: {(new Date(request.deadline)).toLocaleDateString()}</span>
                </div>
                <div className="flex items-center gap-2 text-muted-foreground">
                    <Users className="w-4 h-4 text-primary" />
                    <span>{request.quantity} units needed</span>
                </div>
            </div>
            <Link href={`/requests/${request.id}`} className="mt-2">
                <Button className="w-full bg-primary hover:bg-primary/90 text-white gap-2">
                    View Details <ArrowRight className="w-4 h-4" />
                </Button>
            </Link>
        </div>
    )
}
