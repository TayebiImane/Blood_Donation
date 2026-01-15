import Link from "next/link"
import { BloodTypeBadge } from "@/components/blood-type-badge"
import { UrgencyBadge } from "@/components/urgency-badge"
import { MapPin, Phone, Mail, Building2, ArrowLeft } from "lucide-react"
import ShareButton from "@/components/share-button"
import { API_URL } from "@/lib/constants"
import DonateButton from "@/components/donate-button"
import { getSession } from "@/lib/session"
import MessageCoordinatorBtn from "@/components/message-coordinator-btn"

export default async function RequestDetailPage({ params }: { params: Promise<{ id: string }> }) {
    const [session, request] = await Promise.all([
        getSession(),
        fetch(API_URL + "/annonces/" + (await params).id).then((res) => res.json()).catch(() => null)
    ]);
    return (
        <div className="flex-1 bg-linear-to-br from-primary/5 to-secondary/10 py-12">
            <div className="max-w-4xl mx-auto px-4 sm:px-6">
                <Link href="/requests" className="inline-flex items-center gap-2 text-primary hover:text-primary/80 mb-8">
                    <ArrowLeft className="w-4 h-4" />
                    Back to Requests
                </Link>

                <div className="bg-white rounded-2xl shadow-lg border border-border overflow-hidden">
                    <div className="bg-linear-to-r from-primary/10 to-secondary/10 p-8 border-b border-border">
                        <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-6">
                            <div className="w-full">
                                <div className="flex items-center justify-between gap-4 mb-4">
                                    <BloodTypeBadge type={request.bloodType} size="lg" />
                                    <UrgencyBadge level={request.urgentLevel} />
                                </div>
                                <h1 className="text-3xl font-bold text-foreground">{request.hospital.hospital_nom} <span className="text-muted-foreground font-medium text-2xl">- {request.hospital.hospital_num}</span></h1>
                                <p className="text-muted-foreground mt-2">{request.description}</p>
                            </div>
                        </div>
                    </div>

                    <div className="p-8 grid grid-cols-1 md:grid-cols-3 gap-8">
                        <div className="md:col-span-2 space-y-8">
                            <div>
                                <h2 className="text-xl font-semibold mb-6">Request Details</h2>
                                <div className="grid grid-cols-2 gap-4">
                                    <div className="bg-secondary/30 border-primary/5 border rounded-lg p-4">
                                        <p className="text-xs text-muted-foreground mb-1">Blood Type</p>
                                        <p className="text-2xl font-bold text-primary">{request.bloodType}</p>
                                    </div>
                                    <div className="bg-secondary/30 border-primary/5 border rounded-lg p-4">
                                        <p className="text-xs text-muted-foreground mb-1">Units Needed</p>
                                        <p className="text-2xl font-bold">{request.quantity}</p>
                                    </div>
                                    <div className="bg-secondary/30 border-primary/5 border rounded-lg p-4">
                                        <p className="text-xs text-muted-foreground mb-1">Urgency</p>
                                        <p className="text-lg font-bold text-red-600 capitalize">{request.urgentLevel.toLocaleLowerCase()}</p>
                                    </div>
                                    <div className="bg-secondary/30 border-primary/5 border rounded-lg p-4">
                                        <p className="text-xs text-muted-foreground mb-1">Deadline</p>
                                        <p className="text-lg font-bold">{new Date(request.deadline).toLocaleDateString()}</p>
                                    </div>
                                </div>
                            </div>

                            <div>
                                <h2 className="text-xl font-semibold mb-4">Location & Contact</h2>
                                <div className="space-y-3">
                                    <div className="flex gap-3">
                                        <Building2 className="w-5 h-5 text-primary shrink-0 mt-1" />
                                        <div>
                                            <p className="font-medium">{request.hospital.hospital_nom} - {request.hospital.hospital_num}</p>
                                            <p className="text-sm text-muted-foreground">{request.user.address}</p>
                                        </div>
                                    </div>
                                    <div className="flex gap-3">
                                        <MapPin className="w-5 h-5 text-primary shrink-0 mt-1" />
                                        <div>
                                            <p className="font-medium">{request.location.ville}</p>
                                            <p className="text-sm text-muted-foreground">Service Area</p>
                                        </div>
                                    </div>
                                    <div className="flex gap-3">
                                        <Phone className="w-5 h-5 text-primary shrink-0 mt-1" />
                                        <div>
                                            <p className="font-medium">{request.user.phoneNumber}</p>
                                            <p className="text-sm text-muted-foreground">Emergency Hotline</p>
                                        </div>
                                    </div>
                                    <div className="flex gap-3">
                                        <Mail className="w-5 h-5 text-primary shrink-0 mt-1" />
                                        <div>
                                            <p className="font-medium">{request.user.email}</p>
                                            <p className="text-sm text-muted-foreground">Contact Email</p>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div>
                                <h2 className="text-xl font-semibold mb-4">Coordinator Information</h2>
                                <div className="bg-secondary/30 border-primary/5 border rounded-lg p-4">
                                    <p className="font-medium">{request.hospital.hospital_nom} - {request.hospital.hospital_num}</p>
                                    <p className="text-sm text-muted-foreground mt-1">Donation Coordinator</p>
                                </div>
                            </div>
                        </div>

                        <div className="md:col-span-1">
                            <div className="bg-secondary/30 border-primary/5 border rounded-xl p-6 sticky top-8 space-y-4">
                                <div className="text-center py-6 border-b border-border pb-6">
                                    <p className="text-3xl font-bold text-primary">{request.quantity}</p>
                                    <p className="text-sm text-muted-foreground">Units Needed</p>
                                </div>


                                {
                                    session?.user.role !== "hospital" ?
                                        <div className="space-y-2">
                                            <DonateButton userId={session?.user.id} requestId={request.id} />
                                            <MessageCoordinatorBtn senderId={session?.user.id} receiverName={request.hospital.hospital_nom} receiverId={request.user.id} />
                                        </div>
                                        :
                                        <p className="text-muted-foreground text-center">Only Citizens Can Donate</p>
                                }

                                <ShareButton />

                                <div className="text-xs text-muted-foreground text-center pt-4 border-t border-border">
                                    <p>Every donation saves 3 lives</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    )
}
