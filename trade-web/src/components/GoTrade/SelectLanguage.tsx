import React, {useMemo} from 'react';
import {css} from "@emotion/css";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import {SelectField} from "@/components/Common/Field/SelectField";
import {OptionProps} from "react-select/dist/declarations/src/components/Option";
import {ITransactionAccount} from "@/types/account";
import useFormService from "@/hooks/useFormService";
import {ReactFCWithChildren} from "@/types";
import {components,} from 'react-select';
import useService from "@/hooks/useService";
import i18n from "i18next";
import {setCookie} from "@/components/Auth/cookies";

const Control: ReactFCWithChildren<any> = ({children, ...props}) => {
    const {type} = props.selectProps.value;
    return (
        <components.Control {...props} className={"flex items-center pl-2"}>
            <img
                src={`/${type}.png`}
                className="h-5 w-auto"
            />
            {children}
        </components.Control>
    )
};
const Option = (props: Partial<OptionProps<any, any, any>>) => {
    const {getStyles, children, innerProps, innerRef, isFocused, isSelected, data} = props;
    const {type}: ITransactionAccount = data;
    const {translate} = useService();
    return (
        <div
            ref={innerRef}
            // @ts-ignore
            className={`${css(getStyles('option', props))} bg-white text-black hover:bg-primary`}
            {...innerProps}
        >
            <div className={"grid grid-cols-7 gap-3 content-center"}>
                <div className={'col-span-5 flex items-center truncate text-xs'}>
                    {translate.header(`${type}`)}
                </div>
            </div>
        </div>
    )
};

const SelectLanguage = () => {
    const languages = [
        {
            type: "vn",
        },
        {
            type: "en",
        }
    ];

    const {values, setValue} = useFormService();

    const handleSelect = (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e.type);
        i18n.changeLanguage(e.type);
        setValue("isOpen",[]);
        setCookie("language", e.type);
    };

    const val = useMemo(() => {
        return languages.find((item: any) => {
            return item.type === (values['selectLanguage'] ? values['selectLanguage'] : i18n.language);
        }) || languages[0];
    }, [values['selectLanguage']]);

    return (
        <SelectField
            name={"selectLanguage"}
            isDisabled={false}
            options={languages}
            callBack={handleSelect}
            components={{Option, Control}}
            // @ts-ignore
            defaultValue={languages[0]}
            value={val}
            canTrigger={false}
            className={"10"}
        >
        </SelectField>
    );
};

export default SelectLanguage;
