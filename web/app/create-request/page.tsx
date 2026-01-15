import CreateRequestForm from "@/components/create-request-form"
import { API_URL } from "@/lib/constants"
import { getSession } from "@/lib/session"
import { redirect } from "next/navigation"

export default async function CreateRequestPage() {
    const session = await getSession()
    if (!session?.accessToken || session.user.role !== "hospital") redirect('/login')
    const user = await fetch(API_URL + "/users/" + session.user.id, {
        headers: {
            "Authorization": `Bearer ${session.accessToken}`
        }
    }).then(res => res.json()).catch(() => null);
    return (
        <div className="flex-1 bg-linear-to-br from-primary/5 to-secondary/10 py-12">
            <div className="max-w-2xl mx-auto px-4">
                <CreateRequestForm userId={user.id} hospitalId={user.hospital?.id} locationId={user.location?.id} />
            </div>
        </div>
    )
}
