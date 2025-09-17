import React from 'react';
import Select from "react-select";
import {PublicBaseSelectProps} from "react-select/dist/declarations/src/Select";
import {OptionProps} from "react-select/dist/declarations/src/components/Option";
import {ReactFCWithChildren} from "@/utils/types";
import {css} from "@emotion/react";

export const Option = (props: Partial<OptionProps<any, any, any>>) => {
    const {cx, getStyles, children, innerProps, innerRef, isDisabled, isFocused, isSelected, data} = props;
    return (
        <div
            ref={innerRef}
            // @ts-ignore
            className={`text-black ${css(getStyles('option', props))} ${isFocused ? 'bg-primary' : ""} ${isSelected ? "bg-secondary" : ""}`}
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
            classNamePrefix="mySelect"
            styles={{
                control: (state) => ({
                    ...state,
                    height: 30,
                    border: 0,
                    // This line disable the blue border
                    boxShadow: 'none'
                }),
            }}
            {...props}
            // @ts-ignore
            components={{IndicatorSeparator: () => null, Option, ...props.components}}
        />
    );
};

export default SelectItem;
