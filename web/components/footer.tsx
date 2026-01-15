import Link from "next/link"
import { Phone, Mail, MapPin, Droplet } from "lucide-react"

export function Footer() {
    return (
        <footer className="bg-foreground text-white mt-16">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
                <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
                    <div className="col-span-1 md:col-span-2">
                        <div className="flex items-center gap-2 font-bold text-xl mb-4">
                            <div className="w-8 h-8 bg-primary rounded-lg flex items-center justify-center text-white text-sm font-bold">
                                <Droplet className="w-5 h-5" />
                            </div>
                            <span>LifeLink</span>
                        </div>
                        <p className="text-white/70 text-sm mb-4">
                            Connecting donors with patients in need. Save lives through blood donation.
                        </p>
                        <div className="flex gap-4">
                            {["facebook", "twitter", "instagram"].map((social) => (
                                <a
                                    key={social}
                                    href="#"
                                    className="w-8 h-8 bg-white/10 hover:bg-white/20 rounded-full flex items-center justify-center transition-colors"
                                >
                                    <span className="text-xs font-bold">{social[0]}</span>
                                </a>
                            ))}
                        </div>
                    </div>

                    {/* Quick Links */}
                    <div>
                        <h3 className="font-semibold mb-4">Quick Links</h3>
                        <ul className="space-y-2 text-sm text-white/70">
                            <li>
                                <Link href="/" className="hover:text-white transition-colors">
                                    Home
                                </Link>
                            </li>
                            <li>
                                <Link href="/requests" className="hover:text-white transition-colors">
                                    Find Blood
                                </Link>
                            </li>
                        </ul>
                    </div>

                    {/* Contact */}
                    <div>
                        <h3 className="font-semibold mb-4">Contact</h3>
                        <ul className="space-y-3 text-sm text-white/70">
                            <li className="flex items-center gap-2">
                                <Phone className="w-4 h-4" />
                                <span>0630450302</span>
                            </li>
                            <li className="flex items-center gap-2">
                                <Mail className="w-4 h-4" />
                                <span>abderrahim.defaoui@gmail.com</span>
                            </li>
                            <li className="flex items-center gap-2">
                                <MapPin className="w-4 h-4" />
                                <span>Available 24/7</span>
                            </li>
                        </ul>
                    </div>
                </div>

                <div className="border-t border-white/10 mt-8 pt-8 text-center text-sm text-white/60">
                    <p>&copy; 2025 LifeLink. All rights reserved.</p>
                </div>
            </div>
        </footer>
    )
}
