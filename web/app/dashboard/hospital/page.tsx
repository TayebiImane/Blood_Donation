import Link from "next/link"
import { Button } from "@/components/ui/button"
import { Plus } from "lucide-react"
import { getSession } from "@/lib/session";
import { API_URL } from "@/lib/constants";
import { Donor, Request, User } from "@/lib/types";
import HospitalDashboardTabs from "@/components/hospital-dashboard";
import { redirect } from "next/navigation";

export default async function HospitalDashboardPage() {
    const session = await getSession()
    if (!session?.accessToken) redirect('/login')
    if (session.user.role !== "hospital") redirect('/')
    const hospital: User = await fetch(API_URL + "/users/" + session?.user.id).then(res => res.json()).catch(() => null);
    const donors: Donor[] = await fetch(API_URL + "/donations/hospital/" + hospital.hospitalId).then(res => res.json()).catch(() => []);
    const requests: Request[] = await fetch(API_URL + "/annonces/hospital/" + hospital.hospitalId).then(res => res.json()).catch(() => []);
    const incomingDonors = Array.isArray(donors) ? donors.filter(donor => !donor.confirmed).length : 0;
    const bloodReceived = Array.isArray(donors) ? donors.filter(donor => donor.confirmed).reduce((total, donor) => total + donor.annonce.quantity, 0) : 0;
    const fulfilledAnnonceIds = Array.isArray(donors) ? new Set(
        donors
            .filter(d => d.confirmed)
            .map(d => d.annonce)
    ) : new Set();

    const fulfillmentRate =
        fulfilledAnnonceIds.size > 0 && requests.length > 0 ?
            (fulfilledAnnonceIds.size / requests.length) * 100 : 0;
    return (
        <>
            <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-6 mb-8">
                <div>
                    <h1 className="text-3xl font-bold text-foreground">Hospital Dashboard</h1>
                    <p className="text-muted-foreground mt-2">{hospital.hospital?.hospital_nom}, {hospital.hospital?.hospital_num.toUpperCase()}</p>
                </div>
                <Link href="/create-request">
                    <Button size="lg" className="bg-primary hover:bg-primary/90 text-white gap-2">
                        <Plus className="w-5 h-5" />
                        Create Blood Request
                    </Button>
                </Link>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
                {[
                    { label: "Active Requests", value: requests.length },
                    { label: "Incoming Donors", value: incomingDonors },
                    { label: "This Month", value: bloodReceived + ` Unit${bloodReceived > 1 ? "s" : ""}` },
                    { label: "Fulfillment Rate", value: `${fulfillmentRate.toFixed(0)}%` },
                ].map((stat, idx) => (
                    <div key={idx} className="bg-white rounded-xl shadow-md border border-border p-6">
                        <p className="text-sm text-muted-foreground mb-1">{stat.label}</p>
                        <p className="text-2xl font-bold text-foreground">{stat.value}</p>
                    </div>
                ))}
            </div>

            <HospitalDashboardTabs donors={donors} units={bloodReceived} requests={requests} />
        </>
    )
}
