"use client"

import { useState } from "react"
import { RequestCard } from "@/components/request-card"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Search, Filter } from "lucide-react"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Request } from "@/lib/types"

export default function Requests({ allRequests }: { allRequests: Request[] }) {
    const [searchQuery, setSearchQuery] = useState("")
    const [selectedBloodType, setSelectedBloodType] = useState("all")
    const [selectedCity, setSelectedCity] = useState("")
    const [selectedUrgency, setSelectedUrgency] = useState("all")

    const filteredRequests = allRequests.filter((req) => {
        const matchesBlood = !selectedBloodType || req.bloodType.includes(selectedBloodType) || selectedBloodType === "all"
        const matchesCity = !selectedCity || req.location.ville.toLowerCase().includes(selectedCity.toLowerCase())
        const matchesUrgency = !selectedUrgency || req.urgentLevel === selectedUrgency || selectedUrgency === "all"
        const matchesSearch =
            !searchQuery ||
            req.bloodType.includes(searchQuery) ||
            req.hospital.hospital_nom.toLowerCase().includes(searchQuery.toLowerCase())

        return matchesBlood && matchesCity && matchesUrgency && matchesSearch
    })
    return (
        <>
            <div className="mb-8">
                <h1 className="text-3xl font-bold mb-2">Blood Requests</h1>
                <p className="text-muted-foreground">Found {filteredRequests.length} blood requests</p>
            </div>

            <div className="bg-white rounded-xl shadow-md border border-border p-6 mb-8">
                <div className="flex items-center gap-2 mb-4">
                    <Filter className="w-5 h-5 text-primary" />
                    <h2 className="font-semibold">Filters</h2>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4">
                    <div>
                        <label className="block text-sm font-medium mb-2">Search</label>
                        <div className="relative">
                            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted-foreground" />
                            <Input
                                placeholder="Blood type or hospital..."
                                value={searchQuery}
                                onChange={(e) => setSearchQuery(e.target.value)}
                                className="pl-10"
                            />
                        </div>
                    </div>

                    <div>
                        <label className="block text-sm font-medium mb-2">Blood Type</label>
                        <Select
                            name="bloodType"
                            value={selectedBloodType}
                            onValueChange={(value) => setSelectedBloodType(value)}
                        >
                            <SelectTrigger className="w-full px-4 py-2">
                                <SelectValue placeholder="Select blood type" />
                            </SelectTrigger>
                            <SelectContent>
                                <SelectItem value="all">All Types</SelectItem>
                                <SelectItem value="O+">O+</SelectItem>
                                <SelectItem value="O-">O-</SelectItem>
                                <SelectItem value="A+">A+</SelectItem>
                                <SelectItem value="A-">A-</SelectItem>
                                <SelectItem value="B+">B+</SelectItem>
                                <SelectItem value="B-">B-</SelectItem>
                                <SelectItem value="AB+">AB+</SelectItem>
                                <SelectItem value="AB-">AB-</SelectItem>
                            </SelectContent>
                        </Select>
                    </div>

                    <div>
                        <label className="block text-sm font-medium mb-2">City</label>
                        <Input
                            placeholder="Enter city..."
                            value={selectedCity}
                            onChange={(e) => setSelectedCity(e.target.value)}
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium mb-2">Urgency</label>
                        <Select
                            name="urgency"
                            value={selectedUrgency}
                            onValueChange={(value) => setSelectedUrgency(value)}
                        >
                            <SelectTrigger className="w-full px-4 py-2">
                                <SelectValue placeholder="Select urgency" />
                            </SelectTrigger>
                            <SelectContent>
                                <SelectItem value="all">All Levels</SelectItem>
                                <SelectItem value="CRITICAL">Critical</SelectItem>
                                <SelectItem value="MEDIUM">Medium</SelectItem>
                                <SelectItem value="LOW">Low</SelectItem>
                            </SelectContent>
                        </Select>
                    </div>

                    <div className="flex items-end">
                        <Button
                            variant="outline"
                            onClick={() => {
                                setSearchQuery("")
                                setSelectedBloodType("")
                                setSelectedCity("")
                                setSelectedUrgency("")
                            }}
                            className="w-full"
                        >
                            Clear Filters
                        </Button>
                    </div>
                </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {filteredRequests.length > 0 ? (
                    filteredRequests.map((request) => <RequestCard key={request.id} request={request} />)
                ) : (
                    <div className="col-span-full text-center py-12">
                        <p className="text-muted-foreground text-lg">No requests found matching your filters.</p>
                    </div>
                )}
            </div>
        </>
    )
}