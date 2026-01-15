import SignupForm from "@/components/signup-form"
import { BASE_API_URL } from "@/lib/constants"
import Link from "next/link"


export default async function SignUpPage() {
    const [cities, hospitals] = await Promise.all([
        fetch(BASE_API_URL + "/location")
            .then(res => res.json())
            .catch(() => []),
        fetch(BASE_API_URL + "/hospital")
            .then(res => res.json())
            .catch(() => []),
    ]);
    return (
        <div className="flex-1 bg-linear-to-br from-primary/5 to-secondary/10 py-12">
            <div className="max-w-md mx-auto px-4">
                <div className="bg-white rounded-2xl shadow-lg border border-border p-8">
                    <h1 className="text-3xl font-bold text-center mb-2">Join Us</h1>
                    <p className="text-center text-muted-foreground mb-8">Create your account and start saving lives</p>
                    <SignupForm data={{ cities, hospitals }} />
                    <p className="text-center text-sm text-muted-foreground mt-8">
                        Already have an account?{" "}
                        <Link href="/login" className="text-primary font-semibold hover:underline">
                            Sign In
                        </Link>
                    </p>
                </div>
            </div>
        </div>
    )
}
