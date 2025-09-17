// Import necessary modules
import useService from "@/hooks/useService";
import Link from "@/UI/Link";
import PopupField from "@/UI/Popup/PopupField";
import useFormService from "@/hooks/useFormService";

export default function HeaderNotification() {
    const {values} = useFormService();
    const {translate} = useService();
    const {isOpen} = values;
    const items = [
        {
            type: 'orders',
            time: '27 Dec 4:52 pm',
            text: '68299472 Buy order Placed for nifty 30 Dec 2021 CE 184000 QTY: 50 @ 0.50 in NSE',
            href: '/notifications/1'
        },
        {
            type: 'orders',
            time: '27 Dec 4:52 pm',
            text: '68299472 Buy order Placed for nifty 30 Dec 2021 CE 184000 QTY: 50 @ 0.50 in NSE',
            href: '/notifications/1'
        }, {
            type: 'orders',
            time: '27 Dec 4:52 pm',
            text: '68299472 Buy order Placed for nifty 30 Dec 2021 CE 184000 QTY: 50 @ 0.50 in NSE',
            href: '/notifications/1'
        }, {
            type: 'orders',
            time: '27 Dec 4:52 pm',
            text: '68299472 Buy order Placed for nifty 30 Dec 2021 CE 184000 QTY: 50 @ 0.50 in NSE',
            href: '/notifications/1'
        },
    ];
    const id = "notification";
    return (
        <PopupField id={id}>
            <button
                className="block w-full px-3 py-2 md:p-0 text-gray-700 hover:text-blue-700 flex items-center justify-between w-full md:w-auto"
            >
                <img src="/notification.png" className='hidden md:block h-5 w-auto'/>
            </button>
            <div
                className="z-10 md:absolute overflow-y-auto md:right-2 md:w-96 h-60 flex flex-col items-center text-gray-700 text-sm md:mt-4 py-1 bg-white border border-gray-200 shadow rounded">
                <label
                    className='hidden md:block text-lg font-semibold border-b-2 border-primary my-2 mx-auto pb-2'>{translate.header('notification')}</label>
                {items.map((item: any, index: number) =>
                    <Link key={index} url={item.href}
                          className="w-full hover:bg-gray-100 block px-5 py-2 border-b-2">
                        <div className='flex justify-between mb-4'>
                            <label className='text-secondary uppercase'> {item.type}</label>
                            <label className='text-t-normal text-xs'>{item.time}</label>
                        </div>
                        {item.text}
                    </Link>
                )}
            </div>
        </PopupField>
    );
}
