import React from 'react';
import {LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer} from 'recharts';

const StatisticLineChart = (data: any) => {
    return (
        <ResponsiveContainer width="100%" height="100%">
            <LineChart
                data={data.data}
                margin={{
                    top: 10,
                    right: 0,
                    left: -40,
                    bottom: 10,
                }}
            >
                {/*<CartesianGrid strokeDasharray="3"/>*/}
                <XAxis dataKey="date"
                       height={1}
                       angle={-60}
                       hide={true}
                />
                {/*<YAxis/>*/}
                <Tooltip/>
                <Line type="monotone" dataKey="profitDay" stroke="#ec5966" fill="#fbdadd" dot={false}/>
            </LineChart>
        </ResponsiveContainer>
    );
};

export default StatisticLineChart;