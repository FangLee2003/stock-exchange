import React from 'react';
import {Line} from 'rc-progress';

export default function TwoColorProgressBar({
                                                completedTitle = "",
                                                remainingTitle = "",
                                                completedPercentage,
                                                remainingPercentage
                                            }: {
    completedTitle?: string,
    remainingTitle?: string,
    completedPercentage: number,
    remainingPercentage: number
}) {
    return (
        <div className='text-sm'>
            <div className='flex justify-between text-xs text-t-normal mb-2'>
                <span className=''>{completedTitle}</span>
                <span className=''>{remainingTitle}</span>
            </div>
            <div className='flex justify-between mb-2'>
                <span className='text-secondary'>{completedPercentage}%</span>
                <span className='text-accent'>{remainingPercentage}%</span>
            </div>
            <Line
                percent={completedPercentage}
                strokeColor="#4AC09C"
                trailColor="#F46D75"
            />
        </div>
    );
}