import React, {useEffect, useMemo} from 'react';
import debounce from 'lodash.debounce'
import {InputField} from "@/Fields/InputField";
import {useTabContext} from "@/UI/Tab/ReactTab";
import useFormService from "@/hooks/useFormService";

const SearchSymbol = () => {
    const {setValue} = useFormService();
    const {data, setData} = useTabContext();
    const fetchOptions = async (searchQuery: string) => {
        setData({
            ...data,
            search: searchQuery
        })
    };
    const debounceFn = useMemo(() => debounce(fetchOptions, 150), [data]);

    function handleChange({value}: any) {
        debounceFn(value);
    };

    useEffect(() => {
        setValue("search", "");
    }, [data?.id])
    return (
        <div className={"w-2/5 flex border rounded h-6 px-2 items-center space-x-1.5 border-secondary"}>
            <i className="bi bi-search text-xs"></i>
            <div>
                <InputField name={"search"}
                            callBack={handleChange}
                            className={"text-xs h-6 focus:outline-none bg-transparent w-full"}
                            type="text"/>
            </div>
        </div>
    );
};

export default SearchSymbol;
