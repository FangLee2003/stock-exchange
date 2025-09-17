// Import necessary modules
import * as React from 'react';
import useService from "@/hooks/useService";

export default function InputSelect({name, label, items, defaultItem, ...rest}: {
    name: string,
    label: string,
    items: Array<any>,
    defaultItem?: any
}) {
    const {translate} = useService();
    return (
        <div>
            {label &&
                <label htmlFor={name} className="truncate block text-sm font-medium leading-6 text-gray-900">
                    {translate.form(label)}
                </label>
            }
            <select value={defaultItem?.toUpperCase()} {...rest}>
                {items?.map((item, index) => {
                    return (
                        <option key={index} value={item.id} className={`hover:bg-secondary`}>
                            {item.name}
                        </option>
                    )
                })}
            </select>
        </div>
    );
}
