// Import necessary modules
import {useState} from 'react';
import useService from "@/hooks/useService";
import Link from "@/UI/Link";

export default function Notification({items}: { items: Array<any> }) {
    const [isOpen, setIsOpen] = useState(false);
    const {translate} = useService();

    return (
        <div className="relative">
            <button
                onClick={() => setIsOpen(!isOpen)}
                className="block w-full px-3 py-2 md:p-0 text-gray-700 hover:text-blue-700 flex items-center justify-between w-full md:w-auto"
            >
                <span className='md:hidden'>{translate.header('notification')}</span>
                <svg
                    className="w-4 h-4 mr-1 md:hidden"
                    fill="currentColor"
                    viewBox="0 0 20 20"
                    xmlns="http://www.w3.org/2000/svg"
                >
                    <path
                        fillRule="evenodd"
                        d="M5.293 7.293a1 1 0 011.414 0L10 10.586l3.293-3.293a1 1 0 111.414 1.414l-4 4a1 1 0 01-1.414 0l-4-4a1 1 0 010-1.414z"
                        clipRule="evenodd"
                    />
                </svg>
                <img src="/JOBS/Web Trading/trade-web/public/notification.png" className='hidden md:block h-5 w-auto'/>
            </button>
            {isOpen && (
                <div
                    className="z-10 md:absolute overflow-y-auto md:right-2 md:w-96 h-60 flex flex-col items-center text-gray-700 text-sm md:mt-4 py-1 bg-white border border-gray-200 shadow rounded">
                    <label
                        className='hidden md:block text-lg font-semibold border-b-2 border-primary my-2 mx-auto pb-2'>{translate.header('notification')}</label>
                    {items.map((item, index) =>
                        <Link key={index} href={item.href}
                              className="w-full hover:bg-gray-100 block px-5 py-2 border-b-2">
                            <div className='flex justify-between mb-4'>
                                <label className='text-secondary uppercase'> {item.type}</label>
                                <label className='text-t-normal text-xs'>{item.time}</label>
                            </div>
                            {item.text}
                        </Link>
                    )}
                </div>
            )}
        </div>
    );
}
