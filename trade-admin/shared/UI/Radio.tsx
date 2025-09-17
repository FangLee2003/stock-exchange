// Import necessary modules

// DropDown component
export default function Radio({name, items}: { name: string, items: Array<any> }) {
    return (
        <div className={`flex flex-col`}>
            {items.map((item, index) => {
                return (
                    <label className="inline-flex items-center my-2">
                        <input type="radio" name={name} value={item}
                               className="form-checkbox h-5 w-5 text-blue-600"
                        />
                        <span className="ml-2 text-sm">{item}</span>
                    </label>
                )
            })}
        </div>
    );
}
