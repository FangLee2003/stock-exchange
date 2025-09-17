import React, {useEffect, useState} from "react";
import {ReactFCWithChildren} from "@/types";
import {convertStringToFixed} from "@/utils/help";
import useService from "@/hooks/useService";

const ProfitTable: ReactFCWithChildren<{
    data: any,
}> = ({
          data
      }) => {
    const {translate} = useService();

    const [profitMonthsByYear, setProfitMonthsByYear] = useState({});

    useEffect(() => {
        const groupedData = data?.reduce((acc: any, item: any) => { // acc: accumulator
            const year = item.date.split('-')[0];
            acc[year] = acc[year] || [];
            acc[year].push(item);  // push profitMonth into lists by year key
            return acc;
        }, {});
        setProfitMonthsByYear(groupedData);
    }, [data]);

    return (
        <div className='w-full h-auto bg-white gap-4 mb-4 p-4 border border-white rounded shadow text-dark'>
            <div className='w-full flex lg:flex-col gap-6 justify-evenly text-center'>
                <div className={`flex flex-col lg:grid lg:grid-cols-14 text-sm font-bold`}>
                    <div className={`h-6`}>Year</div>
                    {Array.from({length: 12}, (_, i) => (
                        <div className={`h-6`} key={i + 1}> {translate.master("month")} {i + 1}</div>
                    ))}
                    <div className={`h-6`}>{translate.master("total")}</div>
                </div>
                <div className={"flex justify-around lg:flex-col gap-6"}>
                    {profitMonthsByYear && Object.entries(profitMonthsByYear).map(([year, months]) => (
                        <div className={`flex flex-col lg:grid lg:grid-cols-14`} key={year}>
                            <div className={"font-bold"}>{year}</div>
                            {months?.map((month, monthIndex) => (
                                <div key={monthIndex}
                                     className={month.profitMonth > 0 ? "text-secondary" : "text-accent"}>
                                    {(month.profitMonth && convertStringToFixed(month.profitMonth) + " USD")}
                                </div>
                            ))}
                            <div className={profitMonthsByYear[year][0].total > 0 ? "text-secondary" : "text-accent"}>
                                {(profitMonthsByYear[year][0].total !== 0 && convertStringToFixed(profitMonthsByYear[year][0].total) + " USD")}
                            </div>
                        </div>
                    ))}
                </div>
            </div>
        </div>

    )
}
export default ProfitTable;
