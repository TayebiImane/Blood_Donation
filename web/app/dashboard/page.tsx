import { getSession } from "@/lib/session"
import UserDashboardTabs from "@/components/user-dashboard"
import { API_URL, DONATION_COOLDOWN_DAYS, LIVES_SAVED_PER_DONATION } from "@/lib/constants"
import { Donation } from "@/lib/types"
import { redirect } from "next/navigation"

export default async function DashboardPage() {
    const session = await getSession()
    if (!session?.accessToken) redirect('/login')
    if (session.user.role !== "user") redirect('/')
    const [user, donations] = await Promise.all([
        fetch(API_URL + "/users/" + session?.user.id).then(res => res.json()).catch(() => null),
        fetch(API_URL + "/donations/user/" + session?.user.id).then(res => res.json()).catch(() => []),
    ])


    function getDonationCooldownInfo(donations: Donation[]) {
        if (Array.isArray(donations) === false) {
            return {
                remainingDays: 0,
                progress: 100,
                canDonate: true,
            };
        }
        const confirmedDonations = (donations)
            .filter(d => d.confirmed)
            .sort(
                (a, b) =>
                    new Date(b.applicationDate).getTime() -
                    new Date(a.applicationDate).getTime()
            );

        if (confirmedDonations.length === 0) {
            return {
                remainingDays: 0,
                progress: 100,
                canDonate: true,
            };
        }

        const lastDonationDate = new Date(
            confirmedDonations[0].applicationDate
        );

        const nextEligibleDate = new Date(lastDonationDate);
        nextEligibleDate.setDate(
            nextEligibleDate.getDate() + DONATION_COOLDOWN_DAYS
        );

        const today = new Date();

        const diffInMs = nextEligibleDate.getTime() - today.getTime();
        const remainingDays = Math.max(
            0,
            Math.ceil(diffInMs / (1000 * 60 * 60 * 24))
        );

        const progress =
            ((DONATION_COOLDOWN_DAYS - remainingDays) /
                DONATION_COOLDOWN_DAYS) *
            100;

        return {
            remainingDays,
            confirmedDonations,
            progress: Math.min(100, Math.max(0, progress)),
            canDonate: remainingDays === 0,
        };
    }
    const cooldownInfo = getDonationCooldownInfo(donations);

    return (
        <>
            <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-6 mb-8">
                <div>
                    <h1 className="text-3xl font-bold text-foreground">Your Dashboard</h1>
                    <p className="text-muted-foreground mt-2">Welcome back, {user.username}</p>
                </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                {[
                    { label: "Total Donations", value: cooldownInfo.confirmedDonations?.length || 0 },
                    { label: "Lives Saved", value: (cooldownInfo.confirmedDonations?.length || 0) * LIVES_SAVED_PER_DONATION },
                    { label: "Next Donation", value: cooldownInfo.canDonate ? "Now 🎉" : `${cooldownInfo.remainingDays} days` },
                ].map((stat, idx) => (
                    <div key={idx} className="bg-white rounded-xl shadow-md border border-border p-6">
                        <p className="text-sm text-muted-foreground mb-1">{stat.label}</p>
                        <p className="text-2xl font-bold text-foreground">{stat.value}</p>
                    </div>
                ))}
            </div>

            <UserDashboardTabs user={user} donations={Array.isArray(donations) ? donations : []} cooldownInfo={cooldownInfo} />
        </>
    )
}
