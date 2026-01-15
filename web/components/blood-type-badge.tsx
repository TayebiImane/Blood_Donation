interface BloodTypeBadgeProps {
    type: string
    size?: "sm" | "md" | "lg"
}

const bloodTypeColors = {
    "O+": "bg-red-100 text-red-700 border-red-300",
    "O-": "bg-red-200 text-red-800 border-red-400",
    "A+": "bg-blue-100 text-blue-700 border-blue-300",
    "A-": "bg-blue-200 text-blue-800 border-blue-400",
    "B+": "bg-green-100 text-green-700 border-green-300",
    "B-": "bg-green-200 text-green-800 border-green-400",
    "AB+": "bg-purple-100 text-purple-700 border-purple-300",
    "AB-": "bg-purple-200 text-purple-800 border-purple-400",
}

const sizeConfig = {
    sm: "px-2 py-1 text-xs font-semibold",
    md: "px-3 py-2 text-sm font-bold",
    lg: "px-4 py-3 text-lg font-bold",
}

export function BloodTypeBadge({ type, size = "md" }: BloodTypeBadgeProps) {
    const color = bloodTypeColors[type as keyof typeof bloodTypeColors] || "bg-gray-100 text-gray-700 border-gray-300"

    return <div className={`rounded-lg border ${color} ${sizeConfig[size]} text-center`}>{type}</div>
}
