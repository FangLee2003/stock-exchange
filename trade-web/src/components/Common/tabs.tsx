import React, {useEffect, useState} from 'react';

export default function Tabs({ children }: { children: React.ReactNode[] }) {
    const [active, setActive] = useState("user-info");
    const [isHydrated, setIsHydrated] = useState(false);

    useEffect(() => {
        setIsHydrated(true);
    }, []);

    const tab_items = [
        {
            id: "user-info",
            text: "Thông tin người dùng"
        },
        {
            id: "account-info",
            text: "Thông tin tài khoản"
        }
    ]
    return (
        <div>
            <div className="mb-4">
                <ul className="flex flex-wrap text-sm font-medium text-center text-gray-500 dark:text-gray-400">
                    {tab_items.map((item:any, index:number) =>
                        <li key={index} className="mr-2">
                            <button
                                onClick={() => setActive(item.id)}
                                className={`inline-block px-4 py-3 ${active === item.id ? "text-white bg-blue-600 active" : "text-neutral-500"} rounded shadow`}
                                aria-current="page"
                            >
                                {item.text}
                            </button>
                        </li>
                    )}
                </ul>
            </div>
            <div id="myTabContent">
                {tab_items.map((item:any, index:number) => (
                    <div
                        key={index}
                        className={`${active === item.id ? "" : "hidden"} p-2 rounded-lg"`}
                        id={`${item.id}-tab`}
                        role="tabpanel"
                        aria-labelledby={`${item.id}-tab`}
                    >
                        {isHydrated && (
                            <p className="text-sm text-gray-500 dark:text-gray-400">
                                {children[index]}
                            </p>)
                        }
                    </div>
                ))}
            </div>
        </div>
    );
}