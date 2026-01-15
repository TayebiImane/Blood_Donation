import { getSession } from "@/lib/session"
import { redirect } from "next/navigation"
import AdminDashboardTabs from "@/components/admin-dashboard-tabs"
import { API_URL, LIVES_SAVED_PER_DONATION } from "@/lib/constants"
import { User } from "@/lib/types"


export default async function AdminDashboardPage() {
    const session = await getSession()
    if (!session?.accessToken) redirect('/login')
    if (session.user.role !== "admin") redirect('/')
    const [users, requests] = await Promise.all([
        fetch(API_URL + '/users').then(res => res.json()).catch(() => []),
        fetch(API_URL + '/annonces').then(res => res.json()).catch(() => []),
    ])
    const totalUsers = users.filter((user: { role: string }) => user.role === "user").length.toString()
    const totalHospitals = users.filter((user: { role: string }) => user.role === "hospital").length.toString()
    const totalRequests = requests.length.toString()
    const livesSaved = (totalRequests * LIVES_SAVED_PER_DONATION).toString()
    return (
        <>
            <h1 className="text-3xl font-bold mb-8">Admin Dashboard</h1>
            <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
                {[
                    { label: "Total Users", value: totalUsers },
                    { label: "Active Hospitals", value: totalHospitals },
                    { label: "Total Requests", value: totalRequests },
                    { label: "Lives Saved", value: livesSaved },
                ].map((stat, idx) => (
                    <div key={idx} className="bg-white rounded-xl shadow-md border border-border p-6">
                        <p className="text-sm text-muted-foreground mb-1">{stat.label}</p>
                        <p className="text-2xl font-bold">{stat.value}</p>
                    </div>
                ))}
            </div>

            <AdminDashboardTabs users={users} requests={requests} />
        </>
    )
}
