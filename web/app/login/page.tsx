import LoginForm from "@/components/login-form"
import { getSession } from "@/lib/session";
import { redirect } from "next/navigation";

export default async function LoginPage() {
    const session = await getSession();
    if (session?.accessToken) redirect(session.user.role === "hospital" ? "/dashboard/hospital" : "/dashboard");
    return (
        <div className="flex-1 bg-linear-to-br from-primary/5 to-secondary/10 py-12">
            <div className="max-w-md mx-auto px-4">
                <LoginForm />
            </div>
        </div>
    )
}
