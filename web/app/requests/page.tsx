import Requests from "@/components/requests";
import { API_URL } from "@/lib/constants";

export default async function RequestsPage() {
    const allRequests = await fetch(API_URL + "/annonces").then((res) => res.json()).catch(() => []);
    return (
        <div className="flex-1">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
                <Requests allRequests={allRequests} />
            </div>
        </div>
    )
}
