import React from "react";
import Link from "@/UI/Link";

export default function Footer() {
    const footerData: any = [
        {
            title: "Trading Product",
            children: [
                {
                    title: "Forex",
                    href: "demo"
                },
                {
                    title: "Forex",
                    href: "demo"
                },
                {
                    title: "Indices",
                    href: "demo"
                },
                {
                    title: "Spot Metals",
                    href: "demo"
                }
            ]
        },
        {
            id: 2,
            title: "Partnership",
            children: [
                {
                    title: "Introducing Broker",
                    href: "demo"
                },
                {
                    title: "Regional Representatives",
                    href: "demo"
                },
                {
                    title: "Money Manager",
                    href: "demo"
                },
            ]
        },
        {
            title: "Partnership",
            children: [
                {
                    title: "Money Manager",
                    href: "demo"
                },
                {
                    title: "30% Welcome Bonus",
                    href: "demo"
                },
            ]
        }
    ]
    const aboutData: any = {
        title: "Write to Us",
        email: "Tcmarket@gmail.com",
        emailIcon: "bi bi-envelope",
        children: [
            {
                title: 'Facebook',
                icon: "bi bi-facebook",
                href: "https://www.facebook.com/",
            },
            {
                title: 'Instagram',
                icon: "bi bi-instagram",
                href: "https://www.instagram.com/",
            },
            {
                title: 'Twitter',
                icon: 'bi bi-twitter',
                href: "https://twitter.com/?lang=vi",
            }
        ]
    }
    const copyright = {
        title: "COPYRIGHT © 2023 TC Markets , All rights Reserved",
        relation: [
            {
                title: "Risk Disclosure",
                href: "/demo",
            },
            {
                title: "Legal",
                href: "/demo",
            },
            {
                title: "Privacy Policy",
                href: "/demo",
            }
        ]
    }
    return (
        <footer className="w-full bg-footer text-center text-white">
            <div className={"sm:container sm:mx-auto"}>
                <div className="mx-6 py-10 text-left">
                    <div className="grid-1 grid gap-8 sm:grid-cols-2 lg:grid-cols-4">
                        {footerData.map((item:any, index:number) => {
                            return (
                                <div key={index}>
                                    <h6 className="mb-4 text-xl flex font-semibold uppercase md:justify-start">
                                        {item.title}
                                    </h6>
                                    <div>
                                        {item.children.map((item:any, index:number) => {
                                            return (
                                                <div key={index} className="mb-4">
                                                    <Link
                                                        role={"button"}
                                                        url={item.href}
                                                        className="text-white text-md font-light">
                                                        {item.title}
                                                    </Link>
                                                </div>
                                            )
                                        })}
                                    </div>
                                </div>
                            )
                        })}

                        {/* Contact section */}
                        <div>
                            <h6 className="mb-4 font-semibold uppercase text-left">
                                {aboutData.title}
                            </h6>
                            <div className="my-6 flex justify-start space-x-2">
                                {aboutData.children.map((item:any, index:number) => {
                                    return (
                                        <a key={index} href={item.href}
                                           className="mr-3 text-white">
                                            <i className={item.icon}></i>
                                        </a>
                                    )
                                })}
                            </div>
                            <div className="mb-4 flex items-center justify-start space-x-2">
                                <i className={aboutData.emailIcon}></i>
                                <p>
                                    {aboutData.email}
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
                <div
                    className="flex sm:flex-row flex-col items-center justify-center border-t-2 border-neutral-200 p-6 dark:border-neutral-500 lg:justify-between">
                    <div className="sm:mr-12 my-2">
                        <span>{copyright.title}</span>
                    </div>
                    {/* Social network icons container */}
                    <div className="flex justify-center items-center">
                        {copyright.relation.map((item:any, index:number) => {
                            return (
                                <Link url={item.href} key={index} className=" px-5 border-r-2 border-neutral-100">
                                    {item.title}
                                </Link>
                            )
                        })}
                    </div>
                </div>
            </div>
        </footer>
    )
}
