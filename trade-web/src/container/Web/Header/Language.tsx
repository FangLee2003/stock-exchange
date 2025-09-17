// Import necessary modules
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import {setCookie} from "@/components/Auth/cookies";
import React from "react";
import PopupField from "@/UI/Popup/PopupField";

export default function HeaderLanguage() {
    const id = "languages";
    const {values, setValue} = useFormService();
    const {t, translate, i18n} = useService();
    const {isOpen} = values;
    const languages = [
        {
            type: "vn"
        },
        {
            type: "en"
        }
    ];
    const Render = (item: any, index: number) => {
        const handleClick = async () => {
            await i18n.changeLanguage(item.type);
            setCookie("language", item.type);
            setValue("isOpen", []);
            // window.location.reload();
        };

        return (
            <a role={"button"} key={index}
               className="w-full hover:bg-gray-100 block px-5 py-2" {...item}
               onClick={handleClick}>{translate.header(item.type)}</a>
        )
    }
    return (
        <PopupField id={id}
                    className="absolute text-gray-700 text-sm md:mt-4 py-1 bg-white border border-gray-200 shadow rounded">
            <button
                className="block w-full px-3 py-2 md:p-0 text-gray-700 hover:text-blue-700 flex items-center justify-between w-full md:w-auto"
            >
                <div
                    className="flex gap-1 md:bg-transparent text-gray-700 md:hover:text-blue-700 block pl-3 pr-4 py-2 md:p-0 rounded focus:outline-none"
                >
                    <img src={`/${t("language")}.png`}
                         className="h-5 w-auto"/>
                    {translate.header(t("language"))}
                </div>
            </button>
            <div
                className={"z-10"}
            >
                {languages.map(Render)}
            </div>
        </PopupField>
    );
}
