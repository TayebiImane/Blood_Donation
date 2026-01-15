"use client"

import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { User, Mail, Lock, Phone, MapPin, Droplet, Building2, Mars, Loader } from "lucide-react"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { useState } from "react"
import { toast } from "sonner"
import { API_URL } from "@/lib/constants"
import { useRouter } from "next/navigation"
import { City, Hospital } from "@/lib/types"

export default function SignupForm({ data }: { data: { cities: City[], hospitals: Hospital[] } }) {
    const [userType, setUserType] = useState<"user" | "hospital">("user")
    const [formData, setFormData] = useState({
        address: "",
        bloodType: "",
        email: "",
        hospitalId: "",
        password: "",
        phoneNumber: "",
        sex: "",
        username: "",
        villeId: "",
    })
    const [agreedToTerms, setAgreedToTerms] = useState(false)
    const [loading, setLoading] = useState(false)
    const router = useRouter()

    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
        const { name, value } = e.target
        setFormData((prev) => ({ ...prev, [name]: value }))
    }

    const handleSubmit = async () => {
        try {
            setLoading(true)
            if (!formData.email || !formData.password || !formData.phoneNumber || !formData.villeId ||
                (userType === "user" && !formData.username) || (userType === "user" && !formData.sex) ||
                (userType === "hospital" && !formData.hospitalId) ||
                (userType === "user" && !formData.bloodType) || (userType === "hospital" && !formData.address)) {
                toast.error("Please fill in all the required fields.")
                return
            }
            const res = await fetch(API_URL + "/users", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({
                    ...formData,
                    username: userType === "hospital" ? data.hospitals.find(h => h.id == formData.hospitalId)?.hospital_nom : formData.username,
                    role: userType,
                }),
            })
            if (!res.ok) {
                toast.error("Failed to create account. Please try again.")
                return;
            }
            toast.success("Account created successfully! You can now log in.")
            router.push("/login")
        }
        catch {
            toast.error("An unexpected error occurred. Please try again.")
        } finally {
            setLoading(false)
        }
    }
    return (
        <>
            <div className="flex gap-2 mb-4 bg-muted p-1 rounded-lg">
                <button
                    onClick={() => setUserType("user")}
                    className={`cursor-pointer flex-1 py-2 px-4 rounded-md transition-colors font-medium text-sm ${userType === "user" ? "bg-primary text-white" : "text-foreground hover:bg-muted-foreground/10"
                        }`}
                >
                    Donor
                </button>
                <button
                    onClick={() => setUserType("hospital")}
                    className={`cursor-pointer flex-1 py-2 px-4 rounded-md transition-colors font-medium text-sm flex items-center justify-center gap-2 ${userType === "hospital" ? "bg-primary text-white" : "text-foreground hover:bg-muted-foreground/10"
                        }`}
                >
                    <Building2 className="w-4 h-4" />
                    Hospital
                </button>
            </div>
            <form className="space-y-4">

                <div>
                    <label className="block text-sm font-medium mb-2">Email Address</label>
                    <div className="relative">
                        <Mail className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                        <Input
                            type="email"
                            name="email"
                            placeholder="abderrahim@gmail.com"
                            value={formData.email}
                            onChange={handleChange}
                            className="pl-10"
                        />
                    </div>
                </div>

                <div>
                    <label className="block text-sm font-medium mb-2">Password</label>
                    <div className="relative">
                        <Lock className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                        <Input
                            type="password"
                            name="password"
                            placeholder="••••••••"
                            value={formData.password}
                            onChange={handleChange}
                            className="pl-10"
                        />
                    </div>
                </div>

                {userType === "hospital" ? <div>
                    <label className="block text-sm font-medium mb-2">Hospital Name</label>
                    <div className="relative">
                        <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                        <Select
                            name="hospitalId"
                            value={formData.hospitalId}
                            onValueChange={(value) => setFormData((prev) => ({ ...prev, hospitalId: value }))}
                        >
                            <SelectTrigger className="w-full pl-10 pr-4">
                                <SelectValue placeholder="Select your hospital" />
                            </SelectTrigger>
                            <SelectContent>
                                {data.hospitals.map((hospital) => (
                                    <SelectItem key={hospital.id} value={hospital.id.toString()}>
                                        {hospital.hospital_nom}
                                    </SelectItem>
                                ))}
                            </SelectContent>
                        </Select>
                    </div>
                </div> :
                    <>
                        <div>
                            <label className="block text-sm font-medium mb-2">Full Name</label>
                            <div className="relative">
                                <User className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                                <Input
                                    type="text"
                                    name="username"
                                    placeholder="Abderrahim"
                                    value={formData.username}
                                    onChange={handleChange}
                                    className="pl-10"
                                />
                            </div>
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">Sex</label>
                            <div className="relative">
                                <Mars className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                                <Select
                                    name="sex"
                                    value={formData.sex}
                                    onValueChange={(value) => setFormData((prev) => ({ ...prev, sex: value }))}
                                >
                                    <SelectTrigger className="w-full pl-10 pr-4">
                                        <SelectValue placeholder="Select your sex" />
                                    </SelectTrigger>
                                    <SelectContent>
                                        <SelectItem value="M">Male</SelectItem>
                                        <SelectItem value="F">Female</SelectItem>
                                    </SelectContent>
                                </Select>
                            </div>
                        </div>
                    </>
                }

                <div>
                    <label className="block text-sm font-medium mb-2">Phone Number</label>
                    <div className="relative">
                        <Phone className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                        <Input
                            type="tel"
                            name="phoneNumber"
                            placeholder="0612345678"
                            value={formData.phoneNumber}
                            onChange={handleChange}
                            className="pl-10"
                        />
                    </div>
                </div>

                <div>
                    <label className="block text-sm font-medium mb-2">City</label>
                    <div className="relative">
                        <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                        <Select
                            name="villeId"
                            value={formData.villeId}
                            onValueChange={(value) => setFormData((prev) => ({ ...prev, villeId: value }))}
                        >
                            <SelectTrigger className="w-full pl-10 pr-4">
                                <SelectValue placeholder="Select a city" />
                            </SelectTrigger>
                            <SelectContent>
                                {data.cities.map((city) => (
                                    <SelectItem key={city.id} value={city.id.toString()}>
                                        {city.ville}
                                    </SelectItem>
                                ))}
                            </SelectContent>
                        </Select>
                    </div>
                </div>
                {userType === "hospital" ? <div>
                    <label className="block text-sm font-medium mb-2">Hospital Address</label>
                    <div className="relative">
                        <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                        <Input
                            type="text"
                            name="address"
                            placeholder="123 Main St, City, Country"
                            value={formData.address}
                            onChange={handleChange}
                            className="pl-10"
                        />
                    </div>
                </div> :

                    <div>
                        <label className="block text-sm font-medium mb-2">Blood Type</label>
                        <div className="relative">
                            <Droplet className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                            <Select
                                name="bloodType"
                                value={formData.bloodType}
                                onValueChange={(value) => setFormData((prev) => ({ ...prev, bloodType: value }))}
                            >
                                <SelectTrigger className="w-full pl-10 pr-4">
                                    <SelectValue placeholder="Select blood type" />
                                </SelectTrigger>
                                <SelectContent>
                                    <SelectItem value="O+">O+ (Universal Donor)</SelectItem>
                                    <SelectItem value="O-">O- (Universal Donor - RH Negative)</SelectItem>
                                    <SelectItem value="A+">A+</SelectItem>
                                    <SelectItem value="A-">A-</SelectItem>
                                    <SelectItem value="B+">B+</SelectItem>
                                    <SelectItem value="B-">B-</SelectItem>
                                    <SelectItem value="AB+">AB+</SelectItem>
                                    <SelectItem value="AB-">AB- (Universal Recipient)</SelectItem>
                                </SelectContent>
                            </Select>
                        </div>
                    </div>}

                <label className="flex items-center gap-2 text-sm">
                    <input
                        type="checkbox"
                        checked={agreedToTerms}
                        onChange={(e) => setAgreedToTerms(e.target.checked)}
                        className="rounded"
                    />
                    <span>
                        I agree to the{" "}
                        <a href="#" className="text-primary hover:underline">
                            Terms of Service
                        </a>
                    </span>
                </label>

                <Button onClick={handleSubmit} type="button" className="w-full bg-primary hover:bg-primary/90 text-white py-2" disabled={loading || !agreedToTerms}>
                    {loading ? <><Loader className="w-4 h-4 animate-spin" /> Loading</> : "Create Account"}
                </Button>
            </form>
        </>
    )
}