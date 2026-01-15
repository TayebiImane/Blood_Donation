import Link from "next/link"
import { Button } from "@/components/ui/button"
import { Droplet, Heart } from "lucide-react"
import { RequestCard } from "@/components/request-card"
import { getSession } from "@/lib/session"
import { API_URL } from "@/lib/constants"
import { Request } from "@/lib/types"
import Image from "next/image"

export default async function Home() {
  const [session, urgentRequests] = await Promise.all([
    getSession(),
    fetch(API_URL + "/annonces")
      .then((res) => res.json())
      .catch(() => []),
  ])
  return (

    <>
      {/* Hero Section */}
      <section className="bg-linear-to-br from-primary/5 to-secondary/10 py-16 md:py-24">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-8 items-center">
            <div>
              <h1 className="text-4xl md:text-5xl font-bold text-foreground mb-6 leading-tight">
                Save Lives Through <span className="text-primary">Blood Donation</span>
              </h1>
              <p className="text-lg text-muted-foreground mb-8">
                Connect with urgent blood requests in your area. Every donation saves up to 3 lives. Be the hero someone
                needs today.
              </p>
              <div className="flex flex-col sm:flex-row gap-4">
                <Link href="/requests">
                  <Button size="lg" className="bg-primary hover:bg-primary/90 text-white w-full sm:w-auto gap-2">
                    <Droplet className="w-5 h-5" />I Want to Donate
                  </Button>
                </Link>
                {session?.user.role !== "user" && <Link href={!session?.accessToken ? "/login" : "/create-request"}>
                  <Button size="lg" variant="outline" className="w-full sm:w-auto gap-2 bg-transparent">
                    <Heart className="w-5 h-5" />I Need Blood
                  </Button>
                </Link>}
              </div>
            </div>
            <div className="hidden md:block">
              <div className="relative">
                <div className="absolute inset-0 bg-linear-to-br from-primary/20 to-secondary/20 rounded-3xl blur-3xl" />
                <div className="relative bg-white rounded-3xl shadow-2xl border border-primary/10 overflow-hidden">
                  <Image src={"/blood.jpg"} width={100} height={100} alt="Blood" className="w-full h-full" />
                  <div className="text-center py-6">
                    <p className="text-3xl font-bold text-primary">50,000+</p>
                    <p className="text-sm text-muted-foreground">Lives Saved This Year</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Search Section
      <section className="py-12 bg-white border-b border-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <h2 className="text-2xl font-bold mb-6">Find Blood Requests</h2>
          <div className="flex flex-col md:flex-row gap-4">
            <div className="flex-1">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                <Input
                  placeholder="Search by blood type..."
                  className="pl-10"
                />
              </div>
            </div>
            <Input
              placeholder="Filter by city..."
              className="flex-1 px-4 py-2"
            />
            <Button variant="outline">Search</Button>
          </div>
        </div>
      </section> */}

      {/* Urgent Requests */}
      <section className="py-16 bg-secondary/20">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between mb-8">
            <div>
              <h2 className="text-2xl font-bold">Urgent Requests</h2>
              <p className="text-muted-foreground mt-1">Critical and high-priority blood requests</p>
            </div>
            <Link href="/requests">
              <Button variant="outline">View All Requests</Button>
            </Link>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {urgentRequests.map((request: Request) => (
              <RequestCard key={request.id} request={request} />
            ))}
          </div>
        </div>
      </section>
    </>
  )
}
