"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Droplet, Calendar, ArrowRight, Loader } from "lucide-react"
import { toast } from "sonner"
import { API_URL } from "@/lib/constants"
import { useRouter } from "next/navigation"

export default function CreateRequestForm({ userId, hospitalId, locationId }: { userId: number, hospitalId: number, locationId: number }) {
    const [step, setStep] = useState(1)
    const [loading, setLoading] = useState(false)
    const [formData, setFormData] = useState({
        bloodType: "",
        quantity: "1",
        urgentLevel: "MEDIUM",
        description: "",
        deadline: "",
    })
    const router = useRouter();

    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target
        setFormData((prev) => ({ ...prev, [name]: value }))
    }

    const handleNext = () => {
        if (step < 4) setStep(step + 1)
    }

    const handleBack = () => {
        if (step > 1) setStep(step - 1)
    }

    const handleSubmit = async () => {
        if (!formData.bloodType || !formData.quantity || !formData.deadline || !formData.description || !formData.urgentLevel) {
            toast.error("Please fill in all required fields.")
            return
        }
        try {
            setLoading(true)
            const res = await fetch(API_URL + "/annonces", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({
                    ...formData,
                    userId: userId,
                    hospitalId,
                    locationId,
                }),
            })
            if (!res.ok) {
                toast.error("Failed to create request. Please try again.")
                return
            }
            toast.success("Request created successfully!")
            setFormData({
                bloodType: "",
                quantity: "1",
                urgentLevel: "MEDIUM",
                description: "",
                deadline: "",
            })
            setStep(1)
            router.push('/')
        } catch {
            toast.error("An error occurred. Please try again.")
        } finally {
            setLoading(false)
        }
    }
    return (
        <div className="bg-white rounded-2xl shadow-lg border border-border p-8">
            <div className="mb-8">
                <div className="flex justify-between mb-4">
                    {[1, 2, 3, 4].map((s) => (
                        <div
                            key={s}
                            className={`w-10 h-10 rounded-full flex items-center justify-center font-bold transition-colors ${s <= step ? "bg-primary text-white" : "bg-muted text-muted-foreground"
                                }`}
                        >
                            {s}
                        </div>
                    ))}
                </div>
                <div className="w-full bg-border rounded-full h-1">
                    <div className="bg-primary rounded-full h-1 transition-all" style={{ width: `${(step / 4) * 100}%` }} />
                </div>
            </div>

            {step === 1 && (
                <div>
                    <h2 className="text-2xl font-bold mb-2">What Blood Type?</h2>
                    <p className="text-muted-foreground mb-8">Select the blood type needed</p>

                    <div className="grid grid-cols-4 gap-3 mb-8">
                        {["O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"].map((type) => (
                            <button
                                key={type}
                                onClick={() => setFormData({ ...formData, bloodType: type })}
                                className={`cursor-pointer py-3 px-2 rounded-lg font-bold border-2 transition-colors text-sm ${formData.bloodType === type
                                    ? "bg-primary text-white border-primary"
                                    : "border-border hover:border-primary"
                                    }`}
                            >
                                {type}
                            </button>
                        ))}
                    </div>
                </div>
            )}

            {step === 2 && (
                <div>
                    <h2 className="text-2xl font-bold mb-2">Quantity</h2>
                    <p className="text-muted-foreground mb-8">Enter the quantity needed</p>

                    <div>
                        <label className="block text-sm font-medium mb-2">Units Needed</label>
                        <div className="relative">
                            <Droplet className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                            <Input
                                type="number"
                                name="quantity"
                                min="1"
                                value={formData.quantity}
                                onChange={handleChange}
                                className="pl-10"
                            />
                        </div>
                    </div>
                </div>
            )}

            {step === 3 && (
                <div>
                    <h2 className="text-2xl font-bold mb-2">When Do You Need It?</h2>
                    <p className="text-muted-foreground mb-8">Set urgency level and deadline</p>

                    <div className="space-y-4">
                        <div>
                            <label className="block text-sm font-medium mb-2">Urgency Level</label>
                            <div className="flex flex-wrap gap-3">
                                {[
                                    { value: "LOW", label: "Low" },
                                    { value: "MEDIUM", label: "Medium" },
                                    { value: "CRITICAL", label: "Critical" },
                                ].map((option) => (
                                    <button
                                        key={option.value}
                                        onClick={() => setFormData({ ...formData, urgentLevel: option.value })}
                                        className={`cursor-pointer flex-1 py-3 px-4 rounded-lg border-2 transition-colors ${formData.urgentLevel === option.value
                                            ? "bg-primary text-white border-primary"
                                            : "border-border hover:border-primary"
                                            }`}
                                    >
                                        <div className="text-sm font-medium">{option.label}</div>
                                    </button>
                                ))}
                            </div>
                        </div>

                        <div>
                            <label className="block text-sm font-medium mb-2">Deadline</label>
                            <div className="relative">
                                <Calendar className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                                <Input
                                    type="date"
                                    name="deadline"
                                    value={formData.deadline}
                                    onChange={handleChange}
                                    className="pl-10"
                                />
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {step === 4 && (
                <div>
                    <h2 className="text-2xl font-bold mb-2">Additional Details</h2>
                    <p className="text-muted-foreground mb-8">Provide any additional information</p>

                    <div>
                        <label className="block text-sm font-medium mb-2">Description</label>
                        <textarea
                            name="description"
                            placeholder="Explain why you need blood, patient condition, any special notes..."
                            value={formData.description}
                            onChange={handleChange}
                            rows={5}
                            className="w-full px-4 py-2 border border-border rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/50"
                        />
                    </div>
                </div>
            )}

            <div className="flex gap-4 mt-8">
                {step > 1 && (
                    <Button variant="outline" onClick={handleBack} className="flex-1 bg-transparent">
                        Back
                    </Button>
                )}
                {step < 4 ? (
                    <Button
                        onClick={handleNext}
                        className="flex-1 bg-primary hover:bg-primary/90 text-white gap-2"
                        disabled={(step === 1 && !formData.bloodType) || (step === 2 && !formData.quantity) || (step === 3 && !formData.deadline)}
                    >
                        Next <ArrowRight className="w-4 h-4" />
                    </Button>
                ) : (
                    <Button onClick={handleSubmit} disabled={loading} className="flex-1 bg-primary hover:bg-primary/90 text-white gap-2">
                        {loading ? <>Submitting <Loader className="w-4 h-4 animate-spin" /></> : <>Submit Request <ArrowRight className="w-4 h-4" /></>}
                    </Button>
                )}
            </div>
        </div>
    )
}