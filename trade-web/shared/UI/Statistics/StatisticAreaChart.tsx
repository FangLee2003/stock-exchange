import React from 'react';
import {AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer} from 'recharts';

const StatisticAreaChart = (data: any) => {
    return (
        <ResponsiveContainer width="100%" height="100%">
            <AreaChart
                data={data.data}
                margin={{
                    top: 20,
                    right: 0,
                    left: -40,
                    bottom: 50,
                }}
            >
                <CartesianGrid strokeDasharray="3"/>
                <XAxis dataKey="date"
                       height={1}
                       angle={-60}
                       style={{
                           fontSize: '.5rem',
                           textAnchor: 'end'
                       }}
                    // hide={true}
                />
                <YAxis/>
                <Tooltip/>
                <Area baseValue="dataMin" type="monotone" dataKey="profitDay" stroke="#ec5966" fill="#fbdadd"/>
            </AreaChart>
        </ResponsiveContainer>
    );
};

export default StatisticAreaChart;