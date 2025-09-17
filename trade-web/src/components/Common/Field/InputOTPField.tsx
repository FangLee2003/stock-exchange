import * as React from "react";
import {HTMLProps, useRef, useState} from "react";
import {Control, Controller} from "react-hook-form";
import OtpInput from 'react-otp-input';
//input field

// khai bao kieu cho cac props
export type InputOTPFieldProps = HTMLProps<HTMLDivElement> & {
    label?: string;
    type?: string;
    id?: string;
    // name và control là bắt buộc dùng để khai báo ở dưới
    name: string;
    control: Control<any>;
};

export function InputOTPField({
                                  name,
                                  control,
                                  label,
                                  id,
                                  ...rest
                              }: InputOTPFieldProps) {
    const inputRefs = useRef<Array<HTMLInputElement | null>>([]); // array has references to input elements
    const [valueInput, setValueInput] = useState('');

    return (
        <Controller
            name={name}
            control={control}
            render={({field, fieldState: { invalid, isTouched, isDirty, error },}) => (
                <>
                    <OtpInput
                        value={valueInput}
                        inputType={"number"}
                        onChange={(e) => {
                            setValueInput(e);
                            field.onChange(e)
                        }}
                        // inputType="number"
                        numInputs={6}
                        containerStyle="flex flex-row items-center justify-between mx-auto w-full max-w-xs"
                        renderInput={(props) => (
                            <div className="w-10 h-10">
                                <input
                                    {...props}
                                    className={"w-full h-full text-center outline-none rounded-xl border border-gray-200 text-lg bg-white focus:bg-gray-50 focus:ring-1 ring-blue-700"}
                                />
                            </div>
                        )}
                    />
                    {error? <p role="alert" className="text-[#bf1650] mb-[-10px]"> {error?.message} </p> : <p role="alert" className="text-[#bf1650] mb-[-10px]"></p>

                    }
                </>

            )}
        />

    );
}
