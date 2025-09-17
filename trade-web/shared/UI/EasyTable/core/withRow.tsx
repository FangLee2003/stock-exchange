import React from "react";
import {ITableRowProps} from "@/types/ITable";

const withRow = (WrappedComponent: (props: ITableRowProps) => any) => {
    // eslint-disable-next-line react/display-name
    return class extends React.Component<any, any> {
        constructor(props: ITableRowProps) {
            super(props);
            this.state = {}
        }

        componentWillUnmount() {
        }

        componentDidMount() {
            console.log("update")
        }

        render() {
            // @ts-ignore
            return <WrappedComponent {...this.props} />;
        }
    };
};

export default withRow;
