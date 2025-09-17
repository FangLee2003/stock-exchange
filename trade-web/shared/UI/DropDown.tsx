// Import necessary modules
import {ReactNode, useState} from 'react';

// DropDown component
export default function DropDown({children, items}: { name: ReactNode, items: Array<any> }) {
    const [isOpen, setIsOpen] = useState(false);
    const show = () => setIsOpen(!isOpen);
    const leave = () => {
        setIsOpen(false);
    }
    return (
        <div className="relative">
            <div
                role={"button"}
                onClick={show}
                className="block w-full pl-3 pr-4 py-2 md:p-0 text-gray-700 hover:text-blue-700 flex items-center justify-between w-full md:w-auto"
            >
                {children}
                <svg
                    className="w-4 h-4 ml-1"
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
            </div>
            {isOpen && ( // if isOpen == true, show dropdown menu
                <div
                    onMouseLeave={leave}
                    className="md:absolute w-auto text-gray-700 text-sm md:mt-4 py-1 bg-white border border-gray-200 shadow rounded">
                    {items.map((item:any, index:number) => {
                            const handleClick = () => {
                                if (item.hasOwnProperty("onClick")) {
                                    item.onClick();
                                    leave();
                                }
                            }
                            return (
                                <a role={"button"} key={index} href={item.href}
                                   className="w-full hover:bg-gray-100 block px-5 py-2" {...item}
                                   onClick={handleClick}>{item.text}</a>
                            )
                        }
                    )}
                </div>
            )}
        </div>
    );
}
