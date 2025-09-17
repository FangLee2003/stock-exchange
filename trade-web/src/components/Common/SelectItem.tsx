import React from 'react';
import Select from "react-select";
import {css} from "@emotion/css";
import {ReactFCWithChildren} from "@/types";
import {PublicBaseSelectProps} from "react-select/dist/declarations/src/Select";
import {OptionProps} from "react-select/dist/declarations/src/components/Option";

export const Option = (props: Partial<OptionProps<any, any, any>>) => {
    const {cx, getStyles,children, innerProps, innerRef, isDisabled, isFocused, isSelected,data} = props;
    return (
        <div
            ref={innerRef}
            // @ts-ignore
            className={`${css(getStyles('option', props))} ${isFocused ? 'bg-red-200' : ""} ${isSelected ? "bg-blue-200" : ""}`}
            {...innerProps}
        >
            {children}
        </div>
    )
};

const SelectItem: ReactFCWithChildren<Partial<PublicBaseSelectProps<any, any, any>>> = ({children, ...props}) => {
    const {options} = props;
    return (
        <Select
            styles={{
                control: (state) => ({
                    ...state,
                    height:46,
                }),

            }}
            {...props}
            // @ts-ignore
            components={{IndicatorSeparator: () => null,Option, ...props.components}}
        />
    );
};

export default SelectItem;
